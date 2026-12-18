# Moduł 9, scena s05. Zdarzenia domenowe i skrzynka nadawcza

**Techniki:** zdarzenie domenowe (odwrócenie zależności), skrzynka nadawcza (transactional outbox), idempotentny odbiorca · **Slajdy:** 9.8
**Kod:** `start/sales/Sales.java`, `start/loyalty/Loyalty.java` · **Test:** `scripts/warsztat.sh test m9/s05` (albo ⌃R w IntelliJ na `S05EquivalenceTest`, `S05DependencyTest` i `S05FailureTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/09-od-monolitu-do-modulow.md`, sekcja „Scena s05”

## Teoria

**Zdarzenie domenowe** to fakt z przeszłości nazwany językiem nadawcy: „opłacono bilety”. Nadawca publikuje je i nie wie, kto słucha. Kierunek zależności się odwraca: odbiorcy znają nadawcę i jego zdarzenia, a nadawca nie zna odbiorców. Zdarzenie niesie wszystko, czego potrzebują odbiorcy, żeby nie musieli wracać do nadawcy z pytaniami.

Zdarzenie dostarczone synchronicznie, w tym samym wątku, odwraca zależność, ale nie usuwa **sprzężenia czasowego**: wyjątek odbiorcy nadal przerywa operację nadawcy. Żeby skutki mogły zawieść niezależnie, zdarzenie zapisuje się w **skrzynce nadawczej**: tabeli w tej samej bazie, w tej samej transakcji co zmiana stanu. Osobny proces dostarcza je później i oznacza jako dostarczone.

Dostarczenie jest **co najmniej raz**: proces może paść po dostarczeniu, a przed oznaczeniem. Dlatego odbiorca musi być **idempotentny**, czyli odporny na powtórzenia. „Dokładnie raz” w praktyce oznacza „co najmniej raz i idempotentny odbiorca”. Zdarzenie nie zastępuje wywołania, gdy nadawca potrzebuje odpowiedzi (np. „czy wystarczy punktów”, scena s02).

## Sytuacja

`Sales.pay` w `start` robi wszystko naraz i w stałej kolejności: obciąża kartę, woła program lojalnościowy, woła powiadomienia, na końcu zmienia status. Są tu dwa problemy:

- **Cykl.** Sprzedaż zna program lojalnościowy, a on woła `sales.emailOf` i `sales.amountOf`. `CinemaApp` musi łączyć je dwuetapowo przez `loyalty.connect(sales)`.
- **Awaria w środku.** Gdy program lojalnościowy rzuci wyjątek, karta jest już obciążona, a rezerwacja ma nadal status `NEW`. Klient może zapłacić drugi raz.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m9/s05 0 1` (0 = start).

1. **Zdarzenie odwraca zależność (`step1`).** Powstaje rekord `TicketsPaid(bookingId, email, amount)` w module sprzedaży i prosta szyna `EventBus`. `Sales` publikuje zdarzenie zamiast wołać dwa moduły, a `Loyalty` i `Notifications` dostają metodę `on(TicketsPaid)`. Metody `emailOf`, `amountOf` i `connect` znikają.
   **Dlaczego:** cykl znika, a nowy odbiorca nie wymaga zmiany sprzedaży. To nadal czysta refaktoryzacja: szyna działa w tym samym wątku, odbiorcy są zapisani w kolejności dawnych wywołań, więc nawet awaria wygląda tak samo jak w start.
2. **Skrzynka nadawcza (`step2`, celowa zmiana zachowania).** `Sales.pay` zmienia status i dopisuje zdarzenie do `Outbox`, co w prawdziwej bazie jest jedną transakcją. `OutboxRelay` pobiera najstarsze zdarzenie, dostarcza je i oznacza jako dostarczone. Po błędzie zostawia je w skrzynce do następnego uruchomienia.
   **Dlaczego:** płatność kończy się sukcesem, nawet gdy program lojalnościowy nie działa. Punkty pojawią się po jego naprawie. Tę zmianę musi zaakceptować biznes, bo klient przez chwilę zobaczy stary stan konta.
3. **Idempotentny odbiorca (`step3`).** Powstaje `ProcessedEvents`, pamięć obsłużonych zdarzeń, osobna dla każdego odbiorcy. `Loyalty` i `Notifications` sprawdzają ją na początku i dopisują identyfikator po wykonaniu pracy.
   **Dlaczego:** po awarii procesu dostarczającego krok 2 nalicza 16 punktów zamiast 8 i wysyła drugi mail. Krok 3 ignoruje powtórkę.

## Na co uważać

- **Jedna skrzynka dla wszystkich odbiorców.** Gdy program lojalnościowy nie działa, zdarzenie zostaje w skrzynce w całości, więc klient nie dostaje też maila. Kolejne zdarzenia czekają za pierwszym, którego nie da się dostarczyć. Kolejność jest zachowana, ale kosztem blokady. W prawdziwym systemie każdy odbiorca ma zwykle własną kolejkę albo własny znacznik postępu, a zdarzenie, które ciągle zawodzi, trafia po kilku próbach na bok.
- **Karta nie jest w transakcji.** Obciążenie karty to wywołanie zewnętrzne. Skrzynka chroni przed rozjechaniem się statusu i zdarzenia, a nie przed awarią między obciążeniem a zapisem.
- **Identyfikator zdarzenia.** Odbiorcy rozpoznają powtórki po `bookingId`, bo rezerwację opłaca się raz. Gdy jedna rezerwacja zacznie wysyłać kilka zdarzeń tego samego typu, zdarzenie potrzebuje własnego identyfikatora.
- Zdarzenie nazwane jak polecenie (`AwardPoints`) albo zdarzenie z samym identyfikatorem, po które odbiorca wraca do nadawcy. W obu przypadkach zależność wraca tylnymi drzwiami.
- Wysłanie zdarzenia do brokera w środku transakcji bez skrzynki. Po wycofaniu transakcji wiadomość już jest w drodze.

## Testy

- `S05EquivalenceTest` - bez awarii i po `deliverEvents` każdy wariant kończy w tym samym stanie: punkty, maile w kolejności, obciążenia karty. Przypadki: jedna płatność, dwie płatności w odwrotnej kolejności, odrzucona druga płatność i sama rezerwacja bez skutków.
- `S05DependencyTest` - `startHasACycleBetweenSalesAndLoyalty` dokumentuje cykl (pomijany, gdy start zawiera już późniejszy krok). `step1HasNoCycles` pokazuje odwrócone strzałki. `outboxKeepsSalesIndependentOfItsReceivers` sprawdza kroki 2 i 3: sprzedaż nie importuje nic, a dostarczaniem zajmuje się moduł `events`.
- `S05FailureTest` - celowe różnice. `step1ChargesTheCardAndLosesThePayment` dokumentuje stan zastany (karta obciążona, status `NEW`). `outboxSeparatesThePaymentFromTheLoyaltyFailure` dowodzi, że od kroku 2 płatność przechodzi, a punkty dochodzą po naprawie. `step2CountsPointsTwiceAfterRedelivery` pokazuje 16 punktów po powtórce, a `step3IgnoresTheRepeatedEvent` poprawne 8 i jeden mail.

## Efekt

Cykl między modułami znika, awaria programu lojalnościowego nie psuje płatności, a powtórzone zdarzenie niczego nie dolicza. Ceną są punkty i maile widoczne z opóźnieniem. Zdarzenia mają trzy poziomy i nie zawsze potrzeba wszystkich: zdarzenie w procesie wystarczy, gdy chodzi o kierunek zależności, skrzynka jest potrzebna, gdy skutek może zawieść niezależnie, a idempotentny odbiorca jest obowiązkowy zawsze, gdy jest skrzynka.
