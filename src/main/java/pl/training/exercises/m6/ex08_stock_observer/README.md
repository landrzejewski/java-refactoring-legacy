# m6/ex08 – Zmiana stanu magazynowego powiadamia trzy systemy na sztywno

**Do sceny:** m6/s08 · **Slajdy:** 6.8 i 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Hard-Coded Notifications with Observer (Kerievsky)
**Kod:** `start/StockLevelService.java`, `start/WarehouseAssembly.java` · kontrakt (nie zmieniaj): `StockOperations`, `StockRepository`, `PurchasingClient`, `StorefrontCache`, `Mailer`, konstruktor `WarehouseAssembly(...)` i `stockLevels()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex08_stock_observer.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Po wydaniu towaru `StockLevelService.decrease` zapisuje nowy stan, a potem sam:

- usuwa kartę produktu z pamięci podręcznej witryny;
- przy niskim stanie (poniżej 5 sztuk) zamawia 50 sztuk w dziale zakupów;
- przy niskim stanie wysyła mail do magazyniera.

Serwis magazynu zależy więc od witryny, zakupów i poczty. Zespół rekomendacji chce wiedzieć o każdej zmianie stanu, ale tylko w czasie trwania kampanii. Jego moduł ma się zapisać na powiadomienia na początku kampanii i wypisać po jej końcu.

## Zadanie

Wprowadź Obserwatora: serwis publikuje zdarzenie `StockDecreased`, a witryna, zakupy i poczta są obserwatorami rejestrowanymi w `WarehouseAssembly`. Rejestracja ma zwracać uchwyt (`Subscription`), którego `cancel()` usuwa dokładnie tę jedną rejestrację.

Nie zmieniaj kolejności skutków, zachowania przy błędach, progu niskiego stanu ani punktu wejścia `WarehouseAssembly`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Zdefiniuj zdarzenie i interfejs obserwatora.** Rekord `StockDecreased(sku, level, belowMinimum)` i `StockListener`. Serwis publikuje zdarzenie zaraz po zapisie, a stare wywołania na razie zostają.
   **Dlaczego:** regułę „niski stan” liczy podmiot, raz. Obserwatorzy jej nie powtarzają. Miejsce publikacji gwarantuje, że przeniesieni odbiorcy zachowają kolejność.
2. **Przenoś odbiorców po jednym w kolejności ze start:** witryna, zakupy, poczta. Każdego rejestruj w `WarehouseAssembly` i usuwaj jego wywołanie i pole z serwisu.
   **Dlaczego:** kolejność rejestracji to kolejność skutków.
3. **Dodaj `subscribe(listener)` zwracające `Subscription`.** Każda rejestracja to osobny obiekt, a `cancel()` usuwa właśnie ją.
   **Dlaczego:** obserwator, którego nikt nie wyrejestruje, żyje tak długo jak podmiot (lapsed listener). To nowe API, a nie refaktoryzacja, więc ma własne testy w `SolutionTest`.

## Na co uważać

- **Kolejność skutków:** zapis, witryna, zakupy, mail (`lowStockInLegacyOrder`).
- **Wyjątek zatrzymuje następnych.** Gdy zakupy nie działają, mail nie wychodzi, a wyjątek dociera do wywołującego. Pętla z `try/catch` wokół obserwatora zmienia to zachowanie. Łapie to `purchasingFailureStopsMail`.
- **Granica niskiego stanu.** 5 sztuk to jeszcze nie niski stan. `<=` w zdarzeniu albo w obserwatorze łapie `fiveIsNotLow`.
- **Wyrejestrowanie po obserwatorze zamiast po rejestracji.** `listeners.remove(listener)` usuwa pierwsze wystąpienie. Przy rejestracjach A, B, A uchwyt trzeciej usunąłby pierwszą, a kolejność zmieniłaby się na B, A. Łapie to `cancelRemovesExactlyThatRegistration`.
- **Rejestracja w trakcie powiadamiania.** Obserwator, który się wyrejestrowuje w `onDecreased`, nie może zepsuć pętli. Rozwiązanie używa `CopyOnWriteArrayList`, która iteruje po migawce.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `StockLevelService` nie importuje `PurchasingClient`, `StorefrontCache` ani `Mailer`.
- O tym, kto słucha i w jakiej kolejności, decyduje tylko `WarehouseAssembly`.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na dwie rzeczy:

- `Registration` to klasa wewnętrzna z tożsamością obiektu. Uchwyt usuwa siebie, a nie „jakiś równy obserwator”.
- Moduł rekomendacji zapisze się przez `subscribe` i wypisze przez `cancel()`. Serwis magazynu nie wie o jego istnieniu.
