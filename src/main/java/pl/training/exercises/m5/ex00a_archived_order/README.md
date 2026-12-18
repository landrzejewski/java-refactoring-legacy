# m5/ex00a – Zamówienie historyczne, które kurier mógłby odebrać

**Do sceny:** m5/s00a · **Slajdy:** 5 (bez numeru) – Dziedziczenie implementacji i podtypowanie · Podtyp behawioralny i zasada podstawienia Liskov
**Technika:** wspólny współpracownik zamiast klasy bazowej, usunięcie podtypowania, test kontraktowy
**Kod:** `start/ArchivedOrder.java`, `start/Fulfillment.java`, `start/ShippingService.java` · kontrakt (nie zmieniaj): `OrderOperations`, `HistoricalOrder`, `FulfillmentOperations`, `Courier`; konstruktory `Order`, `ArchivedOrder`, `ShippingService`, `Fulfillment`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex00a_archived_order.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział raportów importuje zamówienia z lat ubiegłych, żeby liczyć przychód roczny. Klasa `ArchivedOrder extends Order` powstała, „żeby mieć `total()`”. Przy okazji zamówienie historyczne stało się zamówieniem dla całego systemu:

- `Fulfillment` trzyma je w tej samej liście co zamówienia bieżące i odfiltrowuje przez `instanceof`;
- `ShippingService.ship(Order)` przyjmuje je bez sprzeciwu kompilatora i broni się wyjątkiem w czasie działania;
- `ArchivedOrder` nadpisuje `addLine` i `markShipped` wyjątkiem `UnsupportedOperationException`.

Zespół chce dodać „reklamację zamówienia” jako metodę `Order`. Dziś oznacza to kolejną decyzję „a co z archiwalnym?” i kolejne nadpisanie z wyjątkiem.

## Zadanie

Zamówienie historyczne ma dzielić z zamówieniem kod liczący sumę, ale nie typ. Po zmianie nie da się go przekazać do `ShippingService.ship(Order)`, a test kontraktowy zamówienia przechodzi dla wszystkich podtypów `Order`.

Nie zmieniaj kontraktu ani sygnatur konstruktorów.

## Kroki

1. **Przeczytaj grupę „kontrakt zamówienia” w `ArchivedOrderContractTest`.** W `StartTest` jest pomijana przez hook `knownContractViolation()`.
   **Dlaczego:** test kontraktowy woła obiekty przez typ bazowy i dlatego widzi naruszenie, którego test `ArchivedOrder` wołanej przez własną klasę by nie zobaczył.
2. **Rozdziel listy w `Fulfillment`.** Zamówienia historyczne trafiają do `List<ArchivedOrder>`. Usuń `instanceof` z `shipAll` i `revenue`.
   **Dlaczego:** najpierw zmniejszasz liczbę miejsc, które korzystają z podtypowania. Potem usunięcie `extends` nie wymusi zmiany wszystkiego naraz.
3. **Wydziel wspólny kod.** Suma kwot pozycji trafia do współpracownika (np. pakietowa klasa `OrderLines`), z którego korzysta `Order`.
   **Dlaczego:** wspólny kod potrzebuje wspólnego miejsca, a nie wspólnego typu.
4. **Usuń `extends Order`.** `ArchivedOrder` dostaje własne pola, staje się `final` i traci nadpisania z wyjątkami. Usuń `instanceof ArchivedOrder` z `ShippingService`.
   **Dlaczego:** dopiero to usuwa podtypowanie. Wysłanie zamówienia historycznego staje się błędem kompilacji.
5. **Usuń nadpisanie `knownContractViolation()` ze `StartTest`.** Grupa kontraktu ma przejść.

## Na co uważać

- **Filtr usunięty za wcześnie.** Jeśli usuniesz `instanceof` z `shipAll`, zanim historia opuści wspólną listę, `ShippingService` rzuci `IllegalArgumentException`. Łapie to `shipAllSkipsHistory`.
- **Inne znaczenie „suma”.** `Order` pozwala dopisywać pozycje, zamówienie historyczne jest tylko do odczytu. Współpracownik ma liczyć sumę z podanej listy, a nie przechowywać zmienny stan za obie klasy.
- **Test przez własną klasę nic nie wykaże.** Naruszenie widać tylko wtedy, gdy obiekt jest wołany przez `Order` (`historicalPassedAsOrderIsRejectedOnlyAtRuntime`, `everySubtypeCanBeShipped`).

## Gotowe, gdy

- `StartTest` jest zielony bez nadpisanego `knownContractViolation()` (grupa kontraktu działa), a `historicalPassedAsOrderIsRejectedOnlyAtRuntime` jest pomijany, bo zamówienie historyczne nie jest już `Order`.
- W kodzie nie ma `instanceof ArchivedOrder` ani `UnsupportedOperationException`.
- `ArchivedOrder` jest `final` i nie dziedziczy po `Order`.

## Rozwiązanie

`solution/`: `ArchivedOrder` implementuje tylko `HistoricalOrder`, sumę liczy przez `OrderLines.total(...)`. `Fulfillment` ma dwie listy. Zwróć uwagę, że `ShippingService` nie musi już wiedzieć o istnieniu archiwum.
