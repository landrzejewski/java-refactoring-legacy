# Moduł 9, ćwiczenie 3. Rozliczenia, które wołają wszystkich

**Techniki:** Introduce Parameter Object (zdarzenie domenowe), Change Signature, szyna zdarzeń, skrzynka nadawcza (ang. transactional outbox), odbiorca idempotentny · **Slajdy:** 9.5, 9.8
**Kod:** `start/` · **Test:** `mvn test -Dtest=BillingTest` (albo ⌃R w IntelliJ na klasie `BillingTest`)

## Sytuacja

Szkoła językowa wystawia faktury za kursy. Gdy kursant płaci, moduł `billing` obciąża kartę, a potem sam woła dwa inne moduły: `loyalty` nalicza punkty (punkt za każde pełne 10 zł i 20 punktów premii za pierwszą wpłatę), a `notifications` wysyła podziękowanie.

```java
// Billing.pay
cardCharges.add(invoice.id + " " + invoice.amount);
loyalty.awardFor(invoiceId);
notifications.invoicePaid(invoiceId);
invoice.status = "OPLACONA";
```

`Loyalty` i `Notifications` dostają tylko numer faktury, więc po e-mail i kwotę sięgają z powrotem do rozliczeń: `billing.emailOf(invoiceId)`, `billing.amountOf(invoiceId)`. Moduły tworzą cykl. Nie da się ich nawet zbudować konstruktorami, dlatego `LanguageSchoolApp` „dopina” rozliczenia później przez `loyalty.connect(billing)` i `notifications.connect(billing)`.

Dlaczego to boli:

- `Billing` zna wszystkich zainteresowanych płatnością. Każdy nowy odbiorca (np. raport dla księgowości) to zmiana w `Billing.pay`.
- Gdy program lojalnościowy nie działa, `loyalty.awardFor` rzuca wyjątek **po** obciążeniu karty. Faktura zostaje `WYSTAWIONA`, a kursant, który zapłaci jeszcze raz, zostanie obciążony drugi raz.
- `emailOf` i `amountOf` istnieją w API rozliczeń tylko po to, żeby inne moduły mogły dopytać o dane, które rozliczenia już miały w ręku.

## Zadanie

Odwróć zależność: rozliczenia mają ogłaszać fakt „faktura opłacona” jako zdarzenie domenowe, a lojalność i powiadomienia mają go słuchać. Zdarzenie trafia do skrzynki nadawczej w tej samej operacji co opłacenie faktury i jest dostarczane osobno (`deliverEvents`), tak żeby awaria odbiorcy nie przerywała płatności, a ponowne dostarczenie nie liczyło punktów dwa razy. Na końcu między modułami nie może być cyklu, a `billing` nie może zależeć od `loyalty` ani `notifications`.

Nie zmieniaj `LanguageSchoolApi` ani `Faults`: to kontrakt, z którego korzystają testy. Zostaw klasę `start/LanguageSchoolApp` z konstruktorem `LanguageSchoolApp(Faults)` i pakiety `billing`, `loyalty`, `notifications`.

Testy są w trzech grupach:

- `BillingContract` sprawdza zachowanie, gdy nic się nie psuje. Po każdej płatności woła `deliverEvents()`, więc przechodzi na starcie i na rozwiązaniu.
- `BillingOutboxContract` sprawdza zachowanie ze skrzynką nadawczą: płatność przy awarii lojalności, ponowne dostarczenie po awarii, punkty dopiero po dostarczeniu. To **świadoma zmiana zachowania** (punkty pojawiają się z opóźnieniem, slajd 9.8), więc te testy na starcie nie przechodzą. Włączasz je w kroku 3.
- `BillingBoundaries` sprawdza zależności między modułami przez refleksję. Włączasz ją w kroku 5.

## Kroki

Po każdym kroku uruchom `BillingTest`. Grupa `Start` ma być zielona przez cały czas.

1. **Zdarzenie zamiast numeru faktury (Introduce Parameter Object, Change Signature ⌘F6).** W pakiecie `billing` utwórz rekord `InvoicePaid(String invoiceId, String email, int amount)`. Zmień `Loyalty.awardFor(String invoiceId)` na `on(InvoicePaid event)` i `Notifications.invoicePaid(String invoiceId)` na `on(InvoicePaid event)`. W ich treści zamiast `billing.emailOf(...)` i `billing.amountOf(...)` użyj pól zdarzenia. `Billing.pay` tworzy zdarzenie raz i przekazuje je obu modułom. Potem usuń (⌘⌦ Safe Delete) pola `billing`, metody `connect` oraz `Billing.emailOf` i `Billing.amountOf`.
   **Dlaczego:** zdarzenie to fakt z przeszłości nazwany językiem nadawcy i zawiera wszystko, czego potrzebują odbiorcy, więc nie muszą o nic dopytywać (slajd 9.8). To też „język opublikowany” rozliczeń (slajd 9.5): mały, stabilny rekord zamiast dostępu do wnętrza. Po tym kroku odbiorcy nie wołają już rozliczeń i znają z `billing` tylko rekord `InvoicePaid`. Cykl jeszcze istnieje, bo `Billing` wciąż woła odbiorców. Zniknie w kroku 2.

2. **Szyna zdarzeń: nadawca nie zna odbiorców.** Utwórz pakiet `events` z ogólną klasą `EventBus<E>` (`subscribe(Consumer<E>)`, `publish(E)`). `Billing` dostaje w konstruktorze `EventBus<InvoicePaid>` zamiast `Loyalty` i `Notifications`, a w `pay` woła `events.publish(event)`. Odbiorców zapisuje `LanguageSchoolApp`: `events.subscribe(loyalty::on)`, `events.subscribe(notifications::on)`.
   **Dlaczego:** teraz `billing` nie importuje ani `loyalty`, ani `notifications`. Nowy odbiorca to jedna linia w `LanguageSchoolApp`, bez zmian w rozliczeniach. Szyna działa jeszcze synchronicznie, więc zachowanie się nie zmienia i grupa `Start` jest zielona. Awaria lojalności nadal jednak przerywa płatność.

3. **Skrzynka nadawcza.** W pakiecie `billing` dodaj klasę `Outbox` (kolejka zdarzeń: `add`, `next`, `markDelivered`) i klasę `OutboxRelay`, która w `run()` bierze po kolei zaległe zdarzenia, publikuje je na szynie, a potem oznacza jako dostarczone. Gdy publikacja rzuci wyjątek, relay kończy pracę i zostawia zdarzenie w skrzynce. Gdy `faults.crashesNow()` zwróci `true`, relay kończy pracę przed `markDelivered` (tak symulujemy awarię procesu). `Billing.pay` obciąża kartę, oznacza fakturę jako opłaconą i tylko dodaje zdarzenie do skrzynki. Dodaj `Billing.deliverEvents()`, które uruchamia relay, i wywołaj je w `LanguageSchoolApp.deliverEvents()`. `Faults` przekaż do `Billing` w konstruktorze.
   Teraz odkomentuj w `BillingTest` linię `// @Nested class StartOutbox ...`. Jeśli odbiorcy są zapisani w kolejności z kroku 2 (najpierw lojalność), cztery testy tej grupy będą zielone, a `eventDeliveredAgainAfterCrashIsCountedOnce` będzie czerwony aż do kroku 4. To zamierzone: test pokazuje, że ponowne dostarczenie liczy punkty drugi raz.
   **Dlaczego:** zdarzenie zapisane razem z opłaceniem faktury nie może zginąć, a awaria odbiorcy nie cofa płatności ani nie prowadzi do drugiego obciążenia karty (slajd 9.8). Relay najpierw dostarcza, a potem zapisuje, że dostarczył, więc po awarii wyśle zdarzenie jeszcze raz: to dostarczenie „co najmniej raz”. Zatrzymanie na pierwszym błędzie zachowuje kolejność zdarzeń.

4. **Odbiorcy idempotentni.** W `Loyalty` i `Notifications` zapamiętuj numery faktur z obsłużonych zdarzeń (np. `Set<String>`) i pomijaj zdarzenie, które już było. W `Loyalty` zapisz numer dopiero po naliczeniu punktów, czyli po `faults.checkLoyalty()`.
   **Dlaczego:** przy dostarczaniu „co najmniej raz” odbiorca musi bezpiecznie znieść duplikat. Gdyby `Loyalty` zapisała numer przed sprawdzeniem awarii, zdarzenie odrzucone przy awarii byłoby potem pominięte i punkty by przepadły. Po tym kroku cała grupa `StartOutbox` jest zielona.

5. **Ochrona granicy.** Usuń `public` z klas wewnętrznych rozliczeń (`Invoice`, `Outbox`, `OutboxRelay`). Odkomentuj w `BillingTest` linię `// @Nested class StartBoundaries ...` i uruchom test.
   **Dlaczego:** `BillingBoundaries` sprawdza, że między modułami nie ma cyklu i że `billing` nie zależy od swoich odbiorców. Bez takiej kontroli pierwsza pilna poprawka („wyślij maila od razu z `pay`”) przywróci cykl, a nikt tego nie zauważy.

## Gotowe, gdy

- `BillingTest` jest zielony, łącznie z odkomentowanymi grupami `StartOutbox` i `StartBoundaries`.
- `Billing` nie importuje nic z `loyalty` ani `notifications`, a w kodzie nie ma metod `connect`, `emailOf` ani `amountOf`.
- `Billing.pay` nie woła żadnego odbiorcy: tylko obciąża kartę, oznacza fakturę i dodaje zdarzenie do skrzynki.
- Ponowne dostarczenie tego samego zdarzenia nie zmienia punktów ani liczby maili.

## Rozwiązanie

`solution/billing/` (`Billing`, `InvoicePaid`, `Outbox`, `OutboxRelay`), `solution/events/EventBus.java`, odbiorcy w `solution/loyalty/` i `solution/notifications/` oraz `solution/LanguageSchoolApp.java`, która jako jedyna wie, kto słucha zdarzeń. Zwróć uwagę na kolejność w `OutboxRelay.run`: najpierw publikacja, potem `markDelivered`, i dlatego odbiorcy muszą być idempotentni.
