# m1/ex02 – Opłata za kompletację, którą da się sprawdzić tylko w hali magazynu

**Do sceny:** m1/s02 · **Slajdy:** 1.2
**Technika:** Extract Method, przeniesienie do statycznej czystej funkcji, cover and modify (Feathers)
**Kod:** `start/DispatchJob.java` · kontrakt (nie zmieniaj): `Dispatching`, `PickingFee`, konstruktor `DispatchJob()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m1.ex02_picking_fee.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Nocne zadanie `DispatchJob.run()` pobiera z terminala magazynu listy kompletacji partii, liczy dla każdego zamówienia opłatę za kompletację i drukuje podsumowanie. Terminal działa tylko w sieci hali, więc każda zmiana opłaty to wizyta w magazynie i porównywanie wydruków z kalkulatorem. Kierownik magazynu chce w przyszłym kwartale zmienić stawki. Dziś pętla informacji zwrotnej dla tej reguły trwa dzień.

## Zadanie

Wyodrębnij regułę opłaty do publicznej, statycznej, czystej funkcji `fee(int lines, boolean fragile)` i podaj ją w hooku `fee()` w `StartTest`. Pięć pominiętych testów ma się uruchomić i przejść.

Nie zmieniaj:

- wyniku dla żadnego wejścia,
- tego, że `run()` wymaga terminala (zależności usuwa się w części 3),
- konstruktora `DispatchJob`.

## Kroki

1. **Uruchom `StartTest`.** Jeden test przechodzi, a pięć jest pominiętych.
   **Dlaczego:** raport pokazuje stan wyjściowy: reguły nie da się sprawdzić bez hali.
2. **Extract Method:** wyodrębnij liczenie opłaty z pętli do prywatnej metody `fee(int lines, boolean fragile)`. Zamień `o[1] == 1` na argument `boolean` w miejscu wywołania.
   **Dlaczego:** to najmniejszy bezpieczny krok bez testów, wykonywany automatem IDE.
3. **Przenieś metodę do nowej klasy `PickingFeeRule`** jako `public static`. W `StartTest` nadpisz hook `fee()`, podając referencję do metody.
   **Dlaczego:** funkcja bez terminala i bez stanu daje odpowiedź w milisekundach. Pięć testów przestaje być pominiętych.
4. **Nazwij stałe** (opłata podstawowa, liczba darmowych linii, stawka, limit, dopłata) i opisz w Javadoc rozbieżność z instrukcją WMS.
   **Dlaczego:** to pierwsza zmiana pod osłoną testów. Teraz od razu widać, czy nazwanie stałej nie przesunęło granicy.

## Na co uważać

- **Instrukcja WMS mówi „od 5. linii”, a kod nalicza od 6.** Kto nazwie stałą `FROM_LINE = 5` zgodnie z instrukcją i zacznie liczyć dopłatę już za 5. linię (`lines - FROM_LINE + 1`), zmieni zachowanie: 5 linii kosztowałoby 2,90 zamiast 2,50. Łapie to test `surchargeStartsAtSixthLine_manualSaysFifth`. Uwaga: sama zamiana `>` na `>=` przy mnożniku `lines - 5` niczego nie zmienia (za 5. linię dolicza 0,00 zł), więc test jej nie wykryje i nie musi. To ryzyko funkcjonalne ze slajdu 1.2: zgłoś je kierownikowi, nie naprawiaj po cichu.
- **Kolejność limitu i dopłaty.** Limit 15 zł obejmuje tylko opłatę za linie, a dopłata za kruche dochodzi po nim. Elegancki zapis `min(opłata + dopłata, 15)` daje 15,00 zamiast 18,00. Łapie to test `fragileSurchargeAfterCap`.
- **`run()` nadal rzuca wyjątek** w teście (`runNeedsWarehouseTerminal`). Skracasz pętlę dla reguły, która się zmienia, a nie dla całego zadania.

## Gotowe, gdy

- `StartTest`: 6 testów, 0 pominiętych, 0 czerwonych.
- `run()` nie zawiera już żadnej liczby z cennika, tylko wywołanie `PickingFeeRule.fee(...)`.
- `PickingFeeRule` nie importuje niczego poza `java.math`.

## Rozwiązanie

Rozwiązanie jest w `solution/PickingFeeRule.java` i `solution/DispatchJob.java`. Zwróć uwagę na `fee.min(CAP)` przed dopłatą: zachowuje kolejność ze start. Rozbieżność z instrukcją jest opisana w Javadoc, a nie poprawiona.
