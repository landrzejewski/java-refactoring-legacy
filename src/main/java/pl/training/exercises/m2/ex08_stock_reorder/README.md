# m2/ex08 – Nocne uzupełnianie stanów: baza, zegar i EDI bez żadnego szwu

**Do sceny:** m2/s08 · **Slajdy:** 2.8
**Technika:** Extract and Override Call (przejściowo), Parameterize Constructor z Extract Interface, Introduce Instance Delegator (Feathers, rozdz. 25)
**Kod:** `start/NightlyStockReorder.java`, `start/WarehouseDb.java`, `start/SupplierEdi.java` · kontrakt (nie zmieniaj): `ReorderJob`, `StockLevel`, publiczny konstruktor `NightlyStockReorder()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m2.ex08_stock_reorder.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Co noc harmonogram zadań tworzy `NightlyStockReorder` przez refleksję i wywołuje `run()`. Zadanie:

1. otwiera bazę magazynu (`new WarehouseDb()`);
2. odczytuje czas (`Instant.now()`);
3. dla każdego towaru poniżej minimum wysyła statycznie do dostawcy komunikat EDI `REORDER;sku;ilość;czas`.

Poza produkcją baza i bramka EDI zgłaszają wyjątek.

Logistyka chce, żeby zamówienia uzupełniające nie wychodziły w niedziele. Zanim to dodasz, potrzebujesz testu, a dziś żadnego nie da się napisać.

## Zadanie

Wprowadź trzy szwy tymi samymi ruchami co w scenie m2/s08. Zachowaj publiczny konstruktor bezargumentowy i czas życia połączenia z bazą (nowe przy każdym `run()`). Na koniec w `StartTest` nadpisz `hasSeams()` i `seamedJob(...)` tak, żeby testy obserwacji przestały być pomijane.

## Kroki

1. **Nazwij zachowanie i miejsce obserwacji.** Komunikaty EDI tylko dla towarów **poniżej** minimum, z ilością uzupełnienia i znacznikiem czasu. Obserwujesz je w miejscu wysyłki.
2. **Extract and Override Call.** Wyodrębnij do metod `protected`:
   - `loadLevels()` z całym `new WarehouseDb().levels()`;
   - `now()`;
   - `send(channel, message)`.

   W teście użyj anonimowej podklasy. Testy obserwacji mają być zielone.
   **Dlaczego:** najmniejszy szew bez zmiany sygnatur, wprowadzony zanim istnieje test. To rozwiązanie przejściowe.
3. **Parameterize Constructor i Extract Interface.** Utwórz `StockSource` (implementuje go `WarehouseDb`) i konstruktor `(Supplier<StockSource>, Clock, …)`. Konstruktor bezargumentowy przekazuje `WarehouseDb::new` i `Clock.systemUTC()`. Usuń `loadLevels()` i `now()`.
   **Dlaczego:** pod osłoną testów zastępujesz rozwiązanie przejściowe docelowym. Fabryka zachowuje „nowe połączenie przy każdym przebiegu”.
4. **Introduce Instance Delegator.** Utwórz interfejs `EdiSender` zgodny z `SupplierEdi.send` i dodaj go do konstruktora (`SupplierEdi::send` w bezargumentowym). Usuń ostatnią metodę `protected` i podklasę testową.

## Na co uważać

- **Granica minimum.** `available < minimum`, a nie `<=`. Towar B-200 ma dokładnie minimum i nie może zostać zamówiony. Łapie to `reordersBelowMinimumOnly`.
- **Usunięty konstruktor bezargumentowy.** Harmonogram używa refleksji, więc kompilator nie wskaże problemu. Łapie to `publicNoArgConstructorExists`.
- **Baza tworzona raz w konstruktorze** zamiast fabryki: zmiana czasu życia połączenia, a konstrukcja poza produkcją zaczyna rzucać. Łapie to `databaseOpenedOnEveryRun`.
- **Odczyt czasu w pętli** zamiast raz na przebieg daje komunikatom jednej nocy różne znaczniki. To zmiana zachowania, której przy stałym zegarze test nie wykryje. Zostaw odczyt przed pętlą, jak w start, i zastanów się, jaki test by ją złapał.
- **`ServiceLocator` albo `public static` pole z bazą** „dla testów” to antywzorce ze slajdu „Wprowadzanie szwu w kodzie bez testów”.

## Gotowe, gdy

- `StartTest` z nadpisanymi hookami ma wszystkie 4 testy zielone (żaden nie jest pominięty), tak samo `SolutionTest`.
- `NightlyStockReorder` nie zawiera `new WarehouseDb()`, `Instant.now()` bez zegara ani `SupplierEdi.send` poza konstruktorem bezargumentowym.
- W klasie nie ma metod `protected`.

## Rozwiązanie

Rozwiązanie jest w `solution/NightlyStockReorder.java`, `solution/StockSource.java` i `solution/EdiSender.java`, a `WarehouseDb` implementuje `StockSource`. Zwróć uwagę na dwie rzeczy:

- `SolutionTest.seamedJob` adaptuje fabrykę z testu do `Supplier<StockSource>`. Każde wywołanie fabryki to jedno „otwarcie bazy”.
- Krok 2 (podklasa testowa) nie ma osobnego snapshotu w rozwiązaniu. To rozwiązanie przejściowe i zniknęło w kroku 4. Wygląda tak samo jak `Step1Test` w scenie m2/s08.
