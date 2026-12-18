# m4/s09 – Anulowanie zamówienia: warunek z porównań dat zamieniony na regułę `isCancellable`

**Slajdy:** 4.9 (Warunek jako reguła dziedziny · Hermetyzacja warunku · Zachowanie logiki przy przekształcaniu warunków)
**Technika:** rozkład warunku / Decompose Conditional, scalenie wyrażenia warunkowego / Consolidate Conditional Expression (Fowler, wyd. 2); hermetyzacja warunków / Encapsulate Conditionals (R. C. Martin, G28); Command-Query Separation (Meyer)
**Kod:** `start/OrderCancellationController.java`, `start/RefundPolicy.java`, `start/Order.java` · kontrakt (nie zmieniaj): `Status`, `Payments`, konstruktory `Order(String, Status, LocalDateTime, LocalDateTime)`, `OrderCancellationController(Payments)`, `RefundPolicy()` i ich metody publiczne
**Test:** `scripts/warsztat.sh test m4/s09` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Warunek w `if` często zapisuje regułę biznesową językiem implementacji: porównaniami pól, dat i stałych. Czytelnik musi odtworzyć regułę z wyrażenia. Fowler daje dwie techniki:

- **rozkład warunku** nazywa części warunku i gałęzie;
- **scalenie** łączy sprawdzenia prowadzące do tego samego wyniku w jedno wyrażenie, a potem w jedną metodę.

Kod pyta wtedy o regułę („czy można anulować”), a sposób sprawdzenia jest w jednym miejscu.

Mechanika:

1. najmniejsze części do zmiennych albo metod o nazwach opisujących znaczenie, **bez zmiany kolejności**;
2. cały warunek do metody nazwanej według reguły;
3. metoda idzie do klasy, której danych używa (4.5);
4. inne miejsca z tą samą regułą zastępuje się wywołaniem, **ale najpierw testy muszą pokazać, że wszystkie wersje dają te same wyniki**.

Zachowanie logiki:

- `&&` i `||` liczą prawą stronę tylko wtedy, gdy lewa nie rozstrzyga. W `paidAt != null && paidAt.isBefore(limit)` lewa część chroni prawą, więc obie części zostają w tej samej kolejności.
- **Zaprzeczeniem `a.isAfter(b)` jest `!a.isAfter(b)`**, czyli „wcześniej albo w tej samej chwili”, a nie `a.isBefore(b)`. Pomyłka przesuwa granicę o jeden przypadek.
- Metoda nazwana jak pytanie (`isCancellable`) tylko odpowiada. Nie zmienia stanu (CQS), więc można ją wołać dowolnie często.

## Sytuacja

```java
// OrderCancellationController: dwa razy, w canCancel (przycisk w panelu) i w cancel
order.status() == Status.PAID
        && order.shippedAt() == null
        && order.paidAt().plusDays(14).isAfter(now)
// RefundPolicy: prawie to samo
order.status() == Status.PAID
        && order.shippedAt() == null
        && !order.paidAt().plusDays(14).isBefore(now)
```

Dział obsługi klienta chce wydłużyć okres anulowania do 30 dni dla klientów z abonamentem. Dziś trzeba znaleźć wszystkie kopie warunku i rozstrzygnąć, czy kopia z `RefundPolicy` to ta sama reguła.

## Kroki

0. **Przeczytaj `CancellationContractTest`.** `exactlyFourteenDaysAfterPayment` sprawdza granicę obu reguł, a `newOrderWithoutPaymentDate` sprawdza ochronę przed `null`.
1. **Nazwane części (`step1`).** ⌥⌘M na każdej części osobno: `isPaid`, `isNotShipped`, `withinCancellationPeriod`. Kolejność i `&&` bez zmian.
   **Dlaczego:** metody, a nie zmienne. `final boolean withinPeriod = ...` liczy `paidAt().plusDays(14)` od razu, przed sprawdzeniem statusu, i rzuca NPE dla zamówienia NEW. Wywołania połączone `&&` zachowują leniwe obliczanie.
2. **Cała reguła (`step2`).** ⌥⌘M na całym wyrażeniu: `isCancellable(order, now)`. IntelliJ zaproponuje zastąpienie drugiego identycznego fragmentu w `cancel`. Przyjmij.
   **Dlaczego:** dwa zapisy jednej reguły w kontrolerze zamieniają się w jedno pytanie (Consolidate Conditional Expression).
3. **Do zamówienia (`step3`).** F6 na `isCancellable`, cel: `Order`. Okres dostaje nazwę i typ: `CANCELLATION_PERIOD = Period.ofDays(14)`. Kontroler pyta `order.isCancellable(now)`.
   **Dlaczego:** reguła używa tylko danych zamówienia (Information Expert). Kontroler nie wie już nic o datach.
4. **Druga reguła (`step4`).** Spróbuj zastąpić warunek w `RefundPolicy` wywołaniem `order.isCancellable(now)` i uruchom testy. `exactlyFourteenDaysAfterPayment` jest czerwony. Cofnij. Zwrot to osobna reguła: `Order.isRefundable(now)` z własną stałą `REFUND_PERIOD`, a `RefundPolicy` deleguje.
   **Dlaczego:** krok 4 mechaniki pozwala zastąpić duplikat dopiero wtedy, gdy testy pokażą te same wyniki. Tu nie pokazują: na granicy anulowanie jest zabronione, a zwrot dozwolony. Dwie decyzje dostają dwie nazwy i dwie stałe, nawet jeśli dziś obie mają 14 dni (4.10).

## Na co uważać

- **Zmienna zamiast metody w kroku 1.** Część warunku policzona z góry rzuca NPE dla NEW. Łapie to `newOrderWithoutPaymentDate` (próba w `step1`: NPE w `plusDays`).
- **Scalenie dwóch prawie identycznych warunków.** Łapie to `exactlyFourteenDaysAfterPayment` (próba w `step4`: `RefundPolicy` przez `isCancellable`).
- **Odwrócenie porównania.** `!paidAt.plus(...).isBefore(now)` w `isCancellable` „bo tak jest w zwrotach” przesuwa granicę. Łapie to ten sam test (próba w `step4`).
- **Skutek uboczny w zapytaniu.** Gdyby `isCancellable` np. zapisywało decyzję albo zwracało pieniądze, przycisk w panelu wołany przy każdym odświeżeniu robiłby szkody. Łapie to `queryHasNoSideEffects`.

## Testy

`CancellationContractTest<O>` (abstrakcyjny, generyczny po klasie zamówienia, 6 testów) przechodzi dla `start` i każdego kroku:

- anulowanie ze zwrotem i zmianą statusu;
- dokładna granica 14 dni dla obu reguł;
- minuta przed granicą i minuta po niej;
- NEW z `paidAt == null`;
- zamówienie wysłane;
- dwukrotne zapytanie bez skutków.

## Efekt

`order.isCancellable(now)` i `order.isRefundable(now)` to dwie nazwane reguły w jednym miejscu. Okres 30 dni dla abonentów to zmiana w `Order`, a nie przegląd kontrolerów. To, że reguły różnią się granicą, widać w kodzie, a nie tylko w jednym wykrzykniku.

## Pytanie kontrolne

Dlaczego `!paidAt.plusDays(14).isBefore(now)` i `paidAt.plusDays(14).isAfter(now)` to nie ta sama reguła? Dla jakiej chwili `now` dają różne wyniki?
