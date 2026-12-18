# m9/s08 – Płatność, która woła wszystkich: zdarzenia dziedzinowe, skrzynka nadawcza i idempotentny odbiorca

**Slajdy:** 9.8 (Komunikacja synchroniczna i sprzężenie czasowe · Zdarzenia dziedzinowe i odwrócenie zależności · Zdarzenie, polecenie i zapytanie · Skrzynka nadawcza (Transactional Outbox) · Gwarancje dostarczenia i idempotentność odbiorcy)
**Technika:** zdarzenia dziedzinowe zamiast wywołań (Evans, Vernon), Transactional Outbox (Richardson, „Microservices Patterns”, rozdz. 3), idempotentny odbiorca ze skrzynką odbiorczą
**Kod:** `start/orders/PaymentService.java`, `start/loyalty/LoyaltyProgram.java` · kontrakt (nie zmieniaj): `Shop`, `Database`, `PaymentGateway`, `Mailer`; konstruktor `ShopApp(db, gateway, mailer, clock)`
**Test:** `scripts/warsztat.sh test m9/s08` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Gdy moduł zamówień po płatności sam woła lojalność, wysyłkę i powiadomienia, powstają trzy problemy:

- **Zamówienia znają wszystkich zainteresowanych.** Każdy nowy odbiorca, np. statystyki, to zmiana w module zamówień.
- **Cykl zależności.** Wołany moduł wraca do zamówień po dane, więc żadnego z nich nie da się zmienić ani przetestować osobno.
- **Sprzężenie czasowe.** Wyjątek jednego modułu przerywa całą operację i zostawia częściowe skutki, np. karta obciążona, a zamówienie nieopłacone. Niezawodność płatności to w przybliżeniu iloczyn niezawodności wołanych modułów.

**Zdarzenie dziedzinowe** to fakt w czasie przeszłym, w języku modułu, w którym zaszedł: `OrderPaid`.

- Wydawca nie wie, kto słucha. Odbiorcy rejestrują się sami i zależą od wydawcy, a nie odwrotnie.
- Zdarzenie niesie dane potrzebne odbiorcom. Jest częścią interfejsu wydawcy, więc zmienia się je zgodnie wstecz.
- **Polecenie przebrane za zdarzenie**, np. `PointsCalculated` z punktami policzonymi przez zamówienia, niczego nie odwraca. Nadawca nadal decyduje za odbiorcę.
- Wywołanie synchroniczne zostaje tam, gdzie nadawca potrzebuje odpowiedzi, żeby dokończyć operację, np. sprawdzenie stanu magazynu przed przyjęciem zamówienia.

Zdarzenia dostarczane synchronicznie, w tym samym wątku, odwracają zależność, ale **nie usuwają sprzężenia czasowego**.

**Problem podwójnego zapisu.** Zmiana w bazie i wysłanie zdarzenia to dwie operacje. **Skrzynka nadawcza** zapisuje zdarzenie w tej samej bazie i w tej samej transakcji co zmianę. Osobny **przekaźnik** okresowo dostarcza wpisy odbiorcom, ponawia nieudane próby i oznacza wpisy jako dostarczone. W monolicie obywa się to bez brokera.

**Gwarancje dostarczenia:**

- **co najwyżej raz:** zdarzenie może przepaść;
- **co najmniej raz:** zdarzenie może przyjść kilka razy;
- **„dokładnie raz”:** w praktyce co najmniej raz plus deduplikacja u odbiorcy.

Skrzynka nadawcza daje „co najmniej raz”, więc odbiorca musi być **idempotentny**. Najprościej, gdy zapisuje identyfikatory przetworzonych zdarzeń (skrzynka odbiorcza, inbox) w tej samej transakcji co swoją zmianę.

**Spójność ostateczna:** przez chwilę zamówienie jest opłacone, a punktów jeszcze nie ma. Dopuszczalne opóźnienie ustala biznes. Zdarzenia jednego agregatu dostarcza się w kolejności powstania.

## Sytuacja

```java
public void pay(String orderId) {
    OrderView order = orders.find(orderId);
    gateway.charge(orderId, order.total());
    loyalty.awardFor(orderId); // wyjątek tutaj: karta obciążona, zamówienie nieopłacone
    orders.markPaid(orderId, clock.instant());
    shipping.schedule(orderId);
    notifications.orderPaid(order.customerId(), orderId);
}
```

`PaymentService` (moduł `orders`) zna wszystkie moduły. `LoyaltyProgram.awardFor(orderId)` dostaje tylko numer zamówienia i woła z powrotem `orders.find`, co daje cykl `loyalty <-> orders`. Awaria zapisu punktów kończy się obciążoną kartą przy nieopłaconym zamówieniu, bez wysyłki i bez e-maila. Klient płaci ponownie i zostaje obciążony drugi raz.

„Bazę danych” zastępuje `Database`: tabele w pamięci i transakcje, które przy błędzie przywracają stan. `failNextCommit("loyalty.award")` w teście symuluje awarię zapisu w module lojalności.

## Kroki

0. **Przeczytaj testy.** `DomainEventsContractTest` zawiera:
   - przebieg bez awarii, który musi być identyczny we wszystkich wariantach;
   - awarię lojalności;
   - wycofanie transakcji;
   - testy zależności (`SourceDependencies`).

   Zwróć uwagę, które testy rozgałęziają się po hookach. Każde rozgałęzienie to świadoma zmiana zachowania przy awarii.
1. **Synchroniczna szyna i `OrderPaid` (`step1`).** Moduł `events` dostaje `DomainEvents` (`subscribe`/`publish`). `PaymentService` obciąża kartę, zapisuje status i publikuje `OrderPaid(orderId, customerId, total, paidAt)`. Lojalność, wysyłka i powiadomienia rejestrują się w `ShopApp`. Lojalność bierze klienta i kwotę ze zdarzenia. `Orders.ship` publikuje `OrderShipped`.
   **Dlaczego:** zależność się odwraca, cykl znika, a nowy odbiorca to jedna linia w `ShopApp`. Przy awarii odbiorcy zamówienie zostaje jednak opłacone, a `pay()` nadal pada. **To już nie refaktoryzacja:** zmienia się zachowanie przy awarii, co opisuje hook `publishesEvents`.
2. **Skrzynka nadawcza (`step2`).** `markPaid` i `outbox.add(new OrderPaid(...))` są w jednej transakcji `orders.markPaid`, tak samo zmiana statusu i `OrderShipped` w `ship`. `OutboxRelay.deliverPending()` czyta skrzynkę i publikuje. Na razie `ShopApp` woła go od razu po `pay`/`ship`.
   **Dlaczego:** znika podwójny zapis. Nieudane dostarczenie nie przepada, tylko czeka w skrzynce na ponowienie (hook `usesOutbox`).
3. **Przekaźnik jako osobne zadanie (`step3`).** `pay` i `ship` już nie wołają przekaźnika. Robi to `deliverPendingEvents()`, czyli zadanie cykliczne. Nieudane dostarczenie zostaje w skrzynce i przekaźnik idzie dalej.
   **Dlaczego:** dopiero dostarczanie poza wywołaniem usuwa sprzężenie czasowe, więc awaria lojalności nie psuje płatności (hook `deliversAsynchronously`). Testy `Step3Test` pokazują cenę gwarancji „co najmniej raz”: powtórzone skutki i zła kolejność.
4. **Idempotentni odbiorcy i kolejność per zamówienie (`step4`).** `Inbox.firstDelivery(receiver, event)` jest wołane w transakcji odbiorcy razem z jego zmianą. Powiadomienia wysyłają e-mail wewnątrz tej transakcji. `DomainEvent.aggregateId()` pozwala przekaźnikowi wstrzymać dalsze zdarzenia zamówienia, którego wcześniejsze zdarzenie nie doszło.
   **Dlaczego:** ponowne dostarczenie nie dubluje punktów, paczek ani e-maili. Klient nie dostaje informacji o wysyłce przed informacją o płatności.

## Na co uważać

- **Zdarzenie synchroniczne to nie asynchroniczność.** Po kroku 1 wyjątek odbiorcy nadal wraca do `pay()`. Pokazuje to `loyaltyFailureAndPayment` (gałąź kroków 1–2).
- **Zapis do skrzynki poza transakcją.** Gdy zdarzenie trafia do skrzynki w osobnej transakcji, zatwierdzonej przed zmianą statusu, wycofanie zmiany statusu zostawia zdarzenie o niezapisanym fakcie. Łapie to `rollbackLeavesNeitherStatusNorOutboxRow`. Odwrotna kolejność (osobna transakcja po zmianie statusu) przy awarii drugiego zapisu zostawia opłacone zamówienie bez zdarzenia. Tego przypadku scena nie testuje osobno, a usuwa go ta sama poprawka: jedna transakcja.
- **Polecenie przebrane za zdarzenie.** Gdy zamówienia liczą punkty i wysyłają je w zdarzeniu, nadawca nadal zna regułę odbiorcy. Łapie to `ordersDoNotKnowPointsRule`.
- **Odbiorca wracający po dane.** Gdy lojalność dostaje w zdarzeniu tylko `orderId` i woła `orders.find`, cykl wraca. Łapie to `noCycles`.
- **„Co najmniej raz” bez deduplikacji.** Awaria przekaźnika po dostarczeniu, a przed oznaczeniem, powtarza skutki. W `step3` charakteryzuje to `redeliveryDuplicatesEffects`. Odbiorcę bez skrzynki odbiorczej łapie `redeliveryIsIdempotent` (`Step4Test`). Zapis do skrzynki odbiorczej w osobnej transakcji, zatwierdzonej przed zmianą, łapią `loyaltyFailureAndPayment` i `eventsOfOneOrderKeepTheirOrder`: zmiana się wycofuje, wpis w skrzynce zostaje, a ponowienie uznaje zdarzenie za przetworzone i punkty przepadają.
- **Ponawianie bez kolejności.** Przekaźnik, który po nieudanym `OrderPaid` dostarcza `OrderShipped` tego samego zamówienia, myli klienta. W `step3` charakteryzuje to `shippedOvertakesPaid`, a w `step4` łapie `eventsOfOneOrderKeepTheirOrder`.
- **Skutki zewnętrzne poza transakcją.** Obciążenia karty nie cofnie wycofanie naszej bazy. Kompensacja (zwrot) to osobny temat, poza tą sceną. Podobnie z e-mailem w kroku 4: gdy zatwierdzenie transakcji powiadomień nie uda się już po wysłaniu, wpis w skrzynce odbiorczej się wycofa i ponowienie wyśle e-mail drugi raz. Skrzynka odbiorcza chroni przed ponownym dostarczeniem zdarzenia, a nie przed awarią między skutkiem zewnętrznym a zatwierdzeniem.

## Testy

- `DomainEventsContractTest` (abstrakcyjny) ma cztery grupy:
  - **przebieg bez awarii:** identyczny wszędzie, także drugi przebieg przekaźnika i kolejność e-maili;
  - **awaria lojalności:** rozgałęzienie po hookach;
  - **wycofanie transakcji `orders.markPaid`:** w start lojalność nalicza punkty przed nieudanym zapisem statusu;
  - **zależności:** `SourceDependencies.dependencies()` i `cycles()` oraz brak słowa „point” w module zamówień.
- `Step3Test` i `Step4Test` mają po dwa dodatkowe testy na wspólnych scenariuszach z klasy kontraktu:
  - awaria przekaźnika przed oznaczeniem zdarzenia;
  - nieudane `OrderPaid` przed `OrderShipped`.

  `step3` charakteryzuje duplikaty i złą kolejność, `step4` wymaga „raz” i właściwej kolejności.

## Efekt

Moduł zamówień zależy tylko od `events`. Nowy odbiorca płatności nie wymaga w nim zmian, a awaria odbiorcy nie przerywa płatności. Zdarzenie nie zginie między zapisem a wysłaniem i nie zostanie przetworzone dwa razy. Ceną jest spójność ostateczna: punkty pojawiają się po przebiegu przekaźnika, a dopuszczalne opóźnienie trzeba uzgodnić z biznesem.

## Pytanie kontrolne

Dlaczego odbiorca zdarzeń powinien być idempotentny, skoro skrzynka nadawcza zapisuje zdarzenie w tej samej transakcji co zmianę stanu?
