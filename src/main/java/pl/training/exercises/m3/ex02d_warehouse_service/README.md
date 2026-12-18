# m3/ex02d – Magazyn z jednym interfejsem i partner, który nic nie rezerwuje

**Do sceny:** m3/s02d · **Slajdy:** 3.2 (Zasada segregacji interfejsów · ISP: interfejsy ról)
**Technika:** Extract Interface (Fowler) dla każdej roli; przełączanie klientów po jednym
**Kod:** `start/WarehouseService.java`, `start/DropshipWarehouse.java`, `start/PurchasingPlanner.java` · kontrakt (nie zmieniaj): `WarehouseDesk`, `Purchasing`, konstruktory `ShopWarehouse(Map, Map)` i `PurchasingPlanner(List)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex02d_warehouse_service.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`WarehouseService` ma cztery metody: `reserve`, `release`, `lowStock` i `receiveDelivery`. Korzystają z niego trzej klienci:

- **kasa** rezerwuje towar;
- **przyjęcie dostaw** zwiększa stany;
- **zakupy** (`PurchasingPlanner`) pobierają listę braków z własnego magazynu i od partnera dropshipping.

Partner tylko udostępnia stany, ale gruby interfejs zmusił `DropshipWarehouse` do trzech metod zakończonych `UnsupportedOperationException`. Każdy klient, który dostanie partnera jako `WarehouseService`, może się na nich wywrócić, więc mamy naruszenie LSP. Test zakupów potrzebuje dublera z czterema metodami (zobacz `StartTest.plannerOver`).

## Zadanie

Podziel interfejs według ról klientów tak, żeby partner implementował tylko to, co naprawdę robi, a dubler dla zakupów był lambdą. Zachowanie i komunikaty się nie zmieniają.

## Kroki

1. **Wypisz, której metody używa każdy klient.** Zapisz role: rezerwacja (`reserve` + `release`), stany (`lowStock`), przyjęcie (`receiveDelivery`).
   **Dlaczego:** rolę wyznacza potrzeba klienta, a nie podział „jedna metoda = jeden interfejs”.
2. **Utwórz interfejsy ról i niech `WarehouseService` je rozszerza.**
   **Dlaczego:** po tym kroku wszystko się kompiluje, a klientów przełączasz pojedynczo.
3. **Przełącz zakupy na `StockLevels`,** potem kasę i przyjęcie dostaw. Po każdym kroku uruchom testy.
4. **`DropshipWarehouse` implementuje tylko `StockLevels`.** Metody z `UnsupportedOperationException` znikają. Gdy nikt już nie używa `WarehouseService`, usuń go.
5. **Zamień dublera w `StartTest.plannerOver` na lambdę** i ustaw hook `unsupportedOperations()` na 0.

## Na co uważać

- **Jeden magazyn, wiele ról.** Kasa, przyjęcie dostaw i zakupy muszą widzieć ten sam obiekt własnego magazynu. Gdy przy przełączaniu przyjęcia dostaw albo zakupów utworzysz nowy `InMemoryWarehouse`, padnie test `deliveryIsVisibleEverywhere`. Ten sam błąd przy kasie wykrywa test `reserve`.
- **`reserve` i `release` w jednej roli.** Kasa zawsze używa ich razem. Osobne interfejsy dla każdej metody to druga skrajność.
- **Kolejność listy zakupów:** najpierw własny magazyn, potem partner (test `reorderListFromBothSources`).

## Gotowe, gdy

- `StartTest` jest zielony z dublerem-lambdą i hookiem `unsupportedOperations()` równym 0.
- `DropshipWarehouse` nie zawiera `UnsupportedOperationException`, a żaden klient nie zależy od metod, których nie używa.

## Rozwiązanie

`solution/`: `StockReservation`, `StockLevels`, `GoodsReceiving`. `InMemoryWarehouse` implementuje wszystkie trzy role, a `DropshipWarehouse` jedną. `ShopWarehouse` przekazuje każdemu klientowi ten sam obiekt magazynu pod typem jego roli.
