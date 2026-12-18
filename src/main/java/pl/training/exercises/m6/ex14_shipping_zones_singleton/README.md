# m6/ex14 – Tabela stref wysyłki wczytywana przy każdym koszyku

**Do sceny:** m6/s14 · **Slajdy:** 6.14 („Ograniczenie liczby instancji Singletonem”, „Wzorzec Singleton i jego koszty”)
**Technika:** Limit Instantiation with Singleton (Kerievsky), jednoelementowy `enum` (Bloch), konstruktor wstrzykiwalny
**Kod:** `start/ShippingCostCalculator.java`, `start/ShippingZoneTable.java` · kontrakt (nie zmieniaj): `ShippingQuote`, `ShippingZones`, `LoadCounter`, konstruktor `ShippingCostCalculator()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex14_shipping_zones_singleton.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Koszyk tworzy nowy `ShippingCostCalculator` przy każdym przeliczeniu, a każdy kalkulator w konstruktorze parsuje całą tabelę stref (`ShippingZoneTable`). Profilowanie pokazało, że to najdroższa część przeliczenia koszyka. `StartTest.everyCalculatorLoadsTheTable` zapisuje ten pomiar: trzy kalkulatory to trzy wczytania.

To kierunek odwrotny niż w scenie s14. Tam usuwaliśmy Singleton, który był tylko zmienną globalną. Tu jest **zmierzony koszt** wielu równoważnych instancji, więc ograniczenie liczby instancji ma uzasadnienie.

Jest jedna komplikacja. Kampania marketingowa włącza w wybranych koszykach darmową wysyłkę do strefy (`freeShippingTo`). Dziś robi to przez `table.setPrice(...)`, czyli zmienia tabelę tego kalkulatora.

## Zadanie

Spraw, żeby tabela stref była wczytywana raz, a nie przy każdym kalkulatorze. Kalkulator ma dostawać tabelę przez konstruktor, żeby test mógł podać własne strefy.

Nie zmieniaj:

- kosztów, komunikatów błędów ani działania promocji z punktu widzenia koszyka,
- konstruktora `ShippingCostCalculator()` – dotychczasowi klienci mają działać bez zmian,
- klasy `LoadCounter` (to pomiar).

## Kroki

1. **Przeczytaj pomiar w `StartTest` i test `promotionDoesNotLeakToOtherCarts`.**
   **Dlaczego:** pierwszy uzasadnia zmianę, drugi pokazuje warunek jej bezpieczeństwa.
2. **Zrób tabelę niezmienną.** Promocję przenieś do kalkulatora (np. zbiór stref z darmową wysyłką), usuń `setPrice`, a mapy tabeli zbuduj przez `Map.copyOf`.
   **Dlaczego:** Limit Instantiation jest bezpieczny tylko dla obiektu niezmiennego albo celowo współdzielonego. Ten krok niczego jeszcze nie współdzieli, więc testy mają być zielone.
3. **Wydziel interfejs i dodaj konstruktor z parametrem:** `ShippingCostCalculator(ShippingZones zones)`. Stary konstruktor przekazuje do niego `new ShippingZoneTable()`.
   **Dlaczego:** zależność staje się jawna, a test może podać własne strefy (`calculatorWithTestZones`). Bez tego singleton byłby kolejną ukrytą zależnością.
4. **Zamień tabelę na `enum ShippingZoneTable { INSTANCE; ... }`.** Stary konstruktor przekazuje `ShippingZoneTable.INSTANCE`.
   **Dlaczego:** maszyna wirtualna gwarantuje jednokrotną, leniwą i bezpieczną wątkowo inicjalizację. Nie trzeba pisać `getInstance()` z synchronizacją.

## Na co uważać

- **Zmienny singleton to wspólny stan.** Jeśli `setPrice` zostanie w enumie, promocja jednego koszyka da darmową wysyłkę wszystkim. Łapie to `promotionDoesNotLeakToOtherCarts`. Taki błąd psuje też inne testy, a ich wynik zależy od kolejności uruchamiania.
- **Kolejność inicjalizacji w enumie.** Stałe enuma inicjalizują się przed polami statycznymi zadeklarowanymi po nich. Licznik `static AtomicInteger` w samym enumie byłby `null` w chwili tworzenia `INSTANCE`. Bezpośrednie odwołanie do takiego pola w konstruktorze enuma kompilator odrzuca, ale wywołanie przez metodę statyczną (np. `loaded()`) się skompiluje i konstruktor rzuci NPE. Dlatego licznik jest w osobnej klasie `LoadCounter`.
- **Jedna instancja na ClassLoader, nie na proces.** W serwerze aplikacji z kilkoma aplikacjami każda ma własną tabelę.
- **Nie dodawaj `getInstance()` w klasach klientów.** Kalkulator dostaje tabelę przez konstruktor. Domyślną instancję podaje tylko stary konstruktor bezargumentowy.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone. W `SolutionTest` pomiar pokazuje zero nowych wczytań po pierwszym. Po kroku 4 pomiar „przed” w `StartTest` (`everyCalculatorLoadsTheTable`, oczekuje trzech wczytań) pada: to oczekiwany sygnał, że koszt zniknął. Zastąp go w `StartTest` pomiarem „po”, jak `SolutionTest.tableIsLoadedOnce`. Po kroku 3 nadpisz też w `StartTest` hook `calculatorWith(...)` tak jak w `SolutionTest`, inaczej `calculatorWithTestZones` zostaje pominięty.
- `ShippingZoneTable` jest jednoelementowym `enum`, implementuje `ShippingZones` i nie ma metod zmieniających stan.
- `ShippingCostCalculator` ma konstruktor `(ShippingZones)` i nie woła `ShippingZoneTable.INSTANCE` poza konstruktorem bezargumentowym.

## Rozwiązanie

Rozwiązanie jest w `solution/`. Zwróć uwagę na dwie rzeczy:

- Promocja (`freeZones`) to stan jednego koszyka, więc należy do kalkulatora, a nie do współdzielonej tabeli.
- `SolutionTest.tableIsLoadedOnce` najpierw „rozgrzewa” enum jednym wywołaniem. Inicjalizacja jest leniwa, więc pierwsze użycie może wczytać tabelę – to nie jest regresja.
