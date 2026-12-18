# m2/ex04 – Rezerwacja stanów magazynowych: piramida testów dla punktu końcowego, który pisze do plików

**Do sceny:** m2/s04 · **Slajdy:** 2.4
**Technika:** test szeroki → Extract Class → testy jednostkowe i integracyjne → odchudzenie testów szerokich (strategia testowania kodu legacy, Cohn, Fowler)
**Kod:** `start/WarehouseEndpoint.java` · kontrakt (nie zmieniaj): `WarehouseRequests`, konstruktor `WarehouseEndpoint(Path dataDir)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m2.ex04_stock_reservation.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Magazyn przyjmuje żądania `RESERVE;A-100;3`. `WarehouseEndpoint.handle(...)` robi wszystko w jednej metodzie:

- czyta `stock.csv`;
- sprawdza, czy towaru wystarczy;
- przepisuje plik z nowym stanem;
- dopisuje `reservations.log`;
- gdy zostaje mniej niż 5 sztuk, dopisuje alert do `alerts.log`.

`stock.csv` porównuje co miesiąc inwentaryzacja, więc kolejność wierszy ma znaczenie.

Logistyka zapowiada zmianę progu alertu dla wybranych towarów. Dziś każdy test musi przygotować pliki i przejść przez cały punkt końcowy.

## Zadanie

Zbuduj piramidę testów dla tej funkcji:

1. Test szeroki jest już w repozytorium: `WarehouseSystemTest`.
2. Wyodrębnij regułę rezerwacji i obsługę pliku stanów.
3. Napisz dla nich testy jednostkowe i integracyjny.
4. Zostaw przy punkcie końcowym tylko testy, które chronią coś, czego węższe nie widzą.

Odpowiedzi punktu końcowego i format plików mają zostać bez zmian.

## Kroki

1. **Przeczytaj `WarehouseEndpointTest` i `WarehouseSystemTest`.** Przy każdym teście zapisz, czego dotyczy: reguły (obliczenie), pliku (format) czy okablowania i walidacji żądania.
   **Dlaczego:** rodzaj zmiany wyznacza rodzaj testu (slajd „Dobór testu do rodzaju zmiany”).
2. **Extract Class `ReservationRules`**, czyli czyste obliczenie: czy można zarezerwować, ile zostanie, czy to niski stan. Napisz dla niej testy jednostkowe na granicach: o sztukę za dużo, dokładnie cały stan, zostaje 5 i zostaje 4.
   **Dlaczego:** granice reguły sprawdzane w milisekundach, a porażka wskazuje regułę.
3. **Extract Class `CsvStockFile`** z metodami `read()` i `write(...)`. Napisz test integracyjny z prawdziwym plikiem w `@TempDir`, który porównuje **tekst** pliku po zapisie.
   **Dlaczego:** format i kolejność wierszy to odwzorowanie danych na zewnątrz. Test z fake'iem w pamięci ich nie widzi.
4. **Odchudź testy szerokie.** Scenariusze reguły i formatu mają już węższe odpowiedniki. Przy punkcie końcowym zostaw okablowanie (jedno żądanie przez prawdziwe pliki) i walidację żądania. Tę zna tylko punkt końcowy.
   **Dlaczego:** test szeroki zostaje tylko tam, gdzie chroni coś, czego węższe nie sprawdzają (slajd „Strategia testowania kodu legacy”).

## Na co uważać

- **Kolejność wierszy w `stock.csv`.** Przy wyodrębnianiu `CsvStockFile` naturalnym wyborem jest `HashMap` albo `TreeMap`. Obie zmienią kolejność wierszy przy zapisie (`TreeMap` posortuje `A-100` na początek). Łapią to `consecutiveReservations` (system) i `rowOrderPreserved` (integracyjny). Fake w pamięci tego nie zauważy.
- **Granica alertu.** `remaining < 5` a nie `<= 5`. Łapie to `lowStockBoundary`, w systemowym i w jednostkowym.
- **Usunięcie scenariusza przed napisaniem węższego testu** zostawia regułę bez ochrony. Najpierw węższy test, potem usunięcie szerokiego.
- **Odrzucona rezerwacja nie może przepisać pliku.** W start plik zapisuje się dopiero po wszystkich sprawdzeniach. Łapie to `rejectedReservationChangesNothing`.
- **Komunikat `ERR insufficient stock C-300 (3)`** składa się z części reguły i części punktu końcowego. Przy podziale łatwo zgubić nawias albo przedrostek `ERR `. Łapie to `insufficientStock`.

## Gotowe, gdy

- `StartTest` (7 testów) i `SolutionTest` (3) są zielone, tak samo jak Twoje testy jednostkowe i integracyjny.
- `WarehouseEndpoint` nie zawiera progu 5 ani parsowania wierszy CSV.
- Przy punkcie końcowym zostały tylko okablowanie i walidacja żądania.

## Rozwiązanie

Rozwiązanie składa się z:

- `solution/ReservationRules.java`, `solution/CsvStockFile.java`, `solution/WarehouseEndpoint.java`;
- testów `SolutionReservationRulesTest` (jednostkowe), `SolutionStockFileTest` (`@Tag("integration")`) i `SolutionTest` (dziedziczy tylko `WarehouseEndpointTest`).

Zwróć uwagę na trzy rzeczy:

- `CsvStockFile` używa `LinkedHashMap` i ma komentarz, dlaczego.
- `ReservationRules.Outcome` niesie komunikat bez przedrostka `ERR `. Przedrostek należy do protokołu punktu końcowego.
- `SolutionTest` dziedziczy mniej testów niż `StartTest`. To jest efekt pracy, a nie luka. Każdy usunięty scenariusz ma węższy odpowiednik.
