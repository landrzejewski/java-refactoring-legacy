# m7/ex01 – Alert niskiego stanu: zadanie, którego nie da się uruchomić w teście

**Do sceny:** m7/s01 · **Slajdy:** 7.1
**Technika:** Introduce Instance Delegator, Extract Interface, Parameterize Constructor (Feathers)
**Kod:** `start/LowStockAlertJob.java` · kontrakt (nie zmieniaj): `StockLevel`, `WarehouseDb`, `SmsGateway`, konstruktor `LowStockAlertJob()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex01_low_stock_alert.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Co godzinę `LowStockAlertJob` wysyła SMS do kierownika magazynu dla każdego produktu, którego stan spadł poniżej progu. Zadanie samo tworzy połączenie z bazą magazynu (`new WarehouseDb()`), czyta zegar (`Instant.now()`) i woła singleton bramki SMS (`SmsGateway.getInstance()`).

Magazyn chce zmienić regułę: produkty sezonowe mają mieć próg liczony od sprzedaży z ostatniego tygodnia. Bez testu nikt nie odważy się ruszyć tej pętli. Testu nie da się napisać, bo `new WarehouseDb()` i `getInstance()` łączą się z produkcją. `StartTest` pokazuje to wprost: 2 testy zielone, 3 pominięte.

## Zadanie

Wprowadź szwy tak, żeby test mógł podstawić bazę, zegar i bramkę SMS. Harmonogram zadań woła `new LowStockAlertJob()` i ma działać bez zmian.

Nie zmieniaj:

- typów w pakiecie ćwiczenia (`WarehouseDb`, `SmsGateway`, `StockLevel`),
- treści SMS-a,
- reguły progu.

## Kroki

Po każdym kroku uruchom testy.

1. **Extract Interface.** Utwórz `SmsSender` z jedną metodą `send(phone, text)`.
   **Dlaczego:** test potrzebuje tylko tej jednej operacji bramki. Interfejs z całym API operatora trzeba by implementować w każdym teście (ISP).
2. **Introduce Instance Delegator.** Zastąp `SmsGateway.getInstance().send(...)` wywołaniem na polu `SmsSender sms`. Pole ustaw na lambdę `(phone, text) -> SmsGateway.getInstance().send(phone, text)`.
   **Dlaczego:** wywołanie na obiekcie to szew obiektowy, a wywołanie statyczne nim nie jest. Singleton jest dalej pobierany dopiero przy wysyłce, jak w start.
3. **Parameterize Constructor.** Dodaj konstruktor `LowStockAlertJob(Supplier<WarehouseDb>, Clock, SmsSender)`. Bezargumentowy ma delegować: `this(WarehouseDb::new, Clock.systemUTC(), ...)`. W `run()` użyj `warehouse.get()` i `Instant.now(clock)`.
   **Dlaczego:** punkt aktywacji szwów przenosi się do miejsca tworzenia obiektu. Produkcja go nie zauważa, a test go używa.
4. **Włącz testy zachowania.** W `StartTest.newJob` zwróć `new LowStockAlertJob(warehouse, clock, sms::accept)`. Uruchom testy: wszystkie 5 ma być zielonych, żaden pominięty.
   **Dlaczego:** dopiero teraz masz siatkę pod zmianę reguły progu.

## Na co uważać

- **Referencja do metody na singletonie.** Ruch: `SmsGateway.getInstance()::send` w konstruktorze bez parametrów. Referencja wylicza odbiorcę od razu, więc połączenie z operatorem zostaje nawiązane przy tworzeniu zadania, a nie przy wysyłce. Tak samo działa `new WarehouseDb()` w polu albo w konstruktorze. Łapie to `productionConstructorDoesNotConnect`.
- **Gotowa baza zamiast fabryki.** Ruch: konstruktor przyjmuje `WarehouseDb`. Start czytał magazyn przy każdym przebiegu, a gotowy obiekt pokazywałby wciąż stan z chwili utworzenia zadania. Łapie to `readsWarehouseOnEveryRun`.
- **Granica progu.** Stan równy progowi to jeszcze nie alarm. Łapie to `alertsOnlyBelowThreshold`.
- **Zegar.** Pozostawione `Instant.now()` łapie `timestampComesFromTheClock`.
- **Pierwszy szew bez testów.** Kroki 1–3 robisz bez siatki. Używaj automatycznych refaktoryzacji IDE (Extract Interface, Introduce Field, Introduce Parameter) zamiast ręcznego przepisywania.

## Gotowe, gdy

- `StartTest` ma 5 zielonych testów i 0 pominiętych. `SolutionTest` jest zielony.
- W `LowStockAlertJob` nie ma `new WarehouseDb()`, `Instant.now()` bez zegara ani `SmsGateway.getInstance()` poza konstruktorem bez parametrów.
- `SmsSender` ma jedną metodę.

## Rozwiązanie

Rozwiązanie jest w plikach `solution/LowStockAlertJob.java` i `solution/SmsSender.java`. Zwróć uwagę na lambdę w konstruktorze bez parametrów: to ona zachowuje moment łączenia z operatorem. `SolutionTest` ma dodatkowy test `smsSenderHasExactlyOneMethod`.
