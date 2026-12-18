# m5/ex07 – Historia cen, która jest `TreeMap`, i audyt, który czasem milczy

**Do sceny:** m5/s07 · **Slajdy:** 5.7 (Dziedziczenie a hermetyzacja · Kompozycja zamiast dziedziczenia · Skutki · Projektowanie klas do dziedziczenia)
**Technika:** Replace Superclass with Delegate (Fowler), test charakteryzujący przed zmianą
**Kod:** `start/PriceHistory.java` · kontrakt (nie zmieniaj): `PriceHistoryView`, `PriceAudit`; konstruktor `PriceHistory(String, PriceAudit)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex07_price_history.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Przepisy wymagają, żeby sklep przechowywał historię cen i każdą zmianę zapisywał w audycie. `PriceHistory extends TreeMap<LocalDate, BigDecimal>` nadpisuje `put`, które zapisuje wpis w `PriceAudit`. `putAll` (import cennika dostawcy) nie jest nadpisane.

Czy import trafia do audytu, zależy od implementacji `TreeMap.putAll` w JDK. Sprawdziliśmy na JDK 26 (`--release 25`):

| przypadek | czy `putAll` woła `put` |
| --- | --- |
| posortowana mapa (`TreeMap`) do PUSTEJ historii | nie: `TreeMap` buduje drzewo bez `put` |
| posortowana mapa do niepustej historii | tak, dla każdej pozycji |
| nieposortowana mapa (`LinkedHashMap`) do pustej historii | tak, dla każdej pozycji |

Pierwszy import cennika nie zostawia więc śladu w audycie. Nikt tego nie zaplanował – to krucha klasa bazowa w czystej postaci.

## Zadanie

Zastąp dziedziczenie kompozycją: `PriceHistory` ma używać `TreeMap`, a nie nią być. **Zachowanie, łącznie z dziwnym, ma zostać takie samo** – testy w grupie „import cennika (charakterystyka)” je przypinają. Nie zmieniaj kontraktu ani konstruktora.

## Kroki

1. **Przeczytaj grupę „import cennika (charakterystyka)” i uruchom ją na start.** To testy charakteryzujące: opisują, jak jest, a nie jak powinno być.
   **Dlaczego:** bez nich „oczywista” kompozycja zmieni wynik po cichu.
2. **Dodaj prywatne pole `NavigableMap<LocalDate, BigDecimal> prices = new TreeMap<>()`** i przenieś do niego `put` i `priceOn`. Dodaj `size()`.
   **Dlaczego:** pole przejmuje stan, a metody delegują tylko to, czego używają klienci.
3. **Napisz `putAll` jawnie, tak żeby przeszły testy charakteryzujące.** Reguła „pierwszy import posortowanego cennika nie trafia do audytu” musi być teraz zapisana w kodzie i opisana w Javadoc.
   **Dlaczego:** zależność od szczegółu JDK zamieniasz na własną, widoczną regułę. Teraz można o niej rozmawiać z właścicielem audytu.
4. **Usuń `extends TreeMap`, dodaj `final`.**

## Na co uważać

- **Naiwna kompozycja zmienia wynik.** `putAll` jako pętla po `put` wygląda na poprawną i audytuje wszystko, także pierwszy import. Pada `firstSortedImportIsNotAudited`. Jeśli uważasz, że audyt pierwszego importu jest wymagany (pewnie słusznie), to jest to poprawka błędu: osobny commit, osobny test i decyzja właściciela reguły – nie część refaktoryzacji.
- **`putAll` delegujące wprost do pola** (`prices.putAll(newPrices)`) gubi audyt przy imporcie do niepustej historii. Łapie to `importIntoExistingHistoryIsAudited`.
- **Klienci traktujący historię jak mapę.** Po usunięciu `extends` kod przekazujący `PriceHistory` jako `Map` lub `SortedMap` przestaje się kompilować. Kontrakt `PriceHistoryView` celowo tego nie wymaga. `equals` i `toString` pochodzą odtąd z `Object`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `PriceHistory` jest `final`, nie dziedziczy po `TreeMap`, a reguła audytu importu jest opisana w Javadoc `putAll`.

## Rozwiązanie

`solution/PriceHistory.java`. Warunek pierwszego importu sprawdza to samo co `TreeMap.putAll`: pusta historia, źródło `SortedMap` z naturalnym porządkiem (`comparator() == null`). Zwróć uwagę, że ten warunek był w programie od zawsze – tylko nikt go nie widział.
