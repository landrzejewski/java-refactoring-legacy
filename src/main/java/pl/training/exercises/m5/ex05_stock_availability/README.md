# m5/ex05 – Rezerwacja towaru, która ciągnie za sobą cały magazyn

**Do sceny:** m5/s05 · **Slajdy:** 5.5 (Wyodrębnienie interfejsu · Mechanika i kontrakt interfejsu)
**Technika:** Extract Interface (interfejs roli), test kontraktowy interfejsu, fake w testach
**Kod:** `start/StockReservationService.java`, `start/Warehouse.java` · kontrakt (nie zmieniaj): `ReservationOperations`, `ReservationLine`, `ReservationResult`; konstruktory `Warehouse(code, clock)` i `StockReservationService(...)` przyjmujący magazyn
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex05_stock_availability.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`StockReservationService` rezerwuje towar dla zamówienia „wszystko albo nic”. Zależy od klasy `Warehouse`, która obsługuje przyjęcia, wydania, lokalizacje, inwentaryzację i dziennik ruchów (w produkcji około 30 metod, baza danych i czytniki kodów). Serwis woła tylko dwie: `available` i `reserve`.

Zespół sklepu chce rezerwować towar także u dostawcy (dropshipping), który nie jest magazynem. Dziś serwis przyjmuje tylko `Warehouse`, a każdy test serwisu buduje pełny magazyn z zegarem.

## Zadanie

Wyodrębnij interfejs roli z operacjami, których potrzebuje serwis rezerwacji, i przełącz serwis na ten interfejs. Napisz fake tej roli i test kontraktowy, który przechodzi dla magazynu i dla fake'a. Zachowanie z `ReservationContractTest` ma się nie zmienić.

## Kroki

1. **Zbierz metody, których używa serwis.** Tylko `available(sku)` i `reserve(orderId, sku, quantity)`.
   **Dlaczego:** interfejs roli opisuje to, czego potrzebuje klient, a nie wszystko, co umie klasa.
2. **Utwórz interfejs (np. `StockAvailability`) i dodaj `implements` do `Warehouse`.** Opisz kontrakt w Javadoc: brak towaru → `IllegalStateException`, bez zmian stanu.
   **Dlaczego:** `implements` sprawdza sygnatury; zachowanie trzeba nazwać, żeby dało się je testować.
3. **Zmień typ pola i parametru konstruktora serwisu na interfejs.** `new StockReservationService(warehouse)` nadal się kompiluje.
   **Dlaczego:** klient zależy teraz od dwóch operacji, a nie od całej klasy.
4. **Opcjonalnie: metoda `default`** (np. `hasAtLeast(sku, quantity)`) zbudowana wyłącznie z `available`.
   **Dlaczego:** dostanie ją każda implementacja, więc nie może zależeć od magazynu.
5. **Fake i test kontraktowy roli** uruchamiany dla `Warehouse` i dla fake'a.
   **Dlaczego:** fake, który „przechodzi” testy serwisu, ale nie zmniejsza stanu, daje fałszywe poczucie bezpieczeństwa. Test kontraktowy to wykrywa.

## Na co uważać

- **Interfejs nagłówkowy.** Interfejs z wszystkimi metodami `Warehouse` nie zmniejsza zależności, a fake musiałby implementować 30 metod. Rozwiązanie sprawdza to testem `roleHasOnlyTheOperationsTheServiceUses`.
- **Fake niezgodny z kontraktem.** Fake bez sprawdzenia braku towaru albo bez zmniejszania stanu: `reserveReducesAvailable`, `reserveOverAvailableFailsAndChangesNothing`.
- **„Wszystko albo nic”.** Przy przepisywaniu pętli łatwo rezerwować po kolei i przerwać na braku – pierwsza pozycja zostaje zarezerwowana (`reservesNothingWhenAnyLineIsMissing`). Granica: dokładnie dostępna ilość jest rezerwowalna (`exactlyAvailableQuantityCanBeReserved`).
- **Zgodność binarna.** Zmiana typu parametru konstruktora zmienia jego deskryptor. W aplikacji to nie problem; w bibliotece stary konstruktor `StockReservationService(Warehouse)` zostałby jako `@Deprecated` i delegował.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Serwis nie importuje `Warehouse`.
- Interfejs roli ma dokładnie dwie operacje abstrakcyjne, a jego test kontraktowy przechodzi dla magazynu i dla fake'a.

## Rozwiązanie

`solution/StockAvailability.java` (dwie operacje i `default hasAtLeast`), `solution/StockReservationService.java`. Testy rozwiązania: `StockAvailabilityContractTest` z podklasami `WarehouseStockAvailabilityTest` i `FakeStockAvailabilityTest` (ta druga sprawdza też serwis na fake'u i liczbę operacji roli). Dla swojej wersji w `start/` możesz skopiować te testy i podmienić pakiet.
