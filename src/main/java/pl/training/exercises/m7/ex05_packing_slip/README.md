# m7/ex05 – Lista kompletacyjna, która odsiewa, grupuje i drukuje w jednej pętli

**Do sceny:** m7/s05 · **Slajdy:** 7.5
**Technika:** Split Phase (Fowler), Extract Method, Composed Method
**Kod:** `start/PackingSlipPrinter.java` · kontrakt (nie zmieniaj): `SlipPrinter`, `PickItem`, konstruktor bezargumentowy `PackingSlipPrinter`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex05_packing_slip.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Magazyn drukuje dla każdego zamówienia listę kompletacyjną: pozycje pogrupowane po strefach regałów, żeby magazynier przeszedł halę raz. `PackingSlipPrinter.print` w jednej pętli robi trzy rzeczy naraz:

- odsiewa pozycje `null`, pozycje bez SKU i pozycje z zerem sztuk;
- grupuje po strefie, a brak strefy zamienia na „NIEZNANA”;
- liczy sztuki.

Druga pętla drukuje tekst.

Magazyn kupuje skanery, które zamiast tekstu potrzebują etykiet z kodem strefy. Dziś nowy format oznacza kopię całej metody razem z odsiewaniem i grupowaniem.

## Zadanie

Podziel metodę na dwie fazy. Faza 1 buduje strukturę pośrednią (strefy z pozycjami i liczba sztuk), a faza 2 zna tylko tę strukturę i drukuje tekst. Wydruk ma zostać bajt w bajt ten sam.

## Kroki

1. **Przeczytaj `PackingSlipContractTest`.** Zwróć uwagę na testy tego, czego wydruk *nie* robi: nie zmienia listy wywołującego i nie wywraca się na `null`.
   **Dlaczego:** to dokładnie te skutki, które psują „oczywiste uproszczenia” (slajd 7.5, „Wyodrębnianie bez zmiany zachowania”).
2. **Wyodrębnij warunki z pętli:** `pickable(item)` i `zoneOf(item)`.
   **Dlaczego:** to fragmenty z jednym wejściem i jednym wynikiem, czyli najłatwiejszy początek. Nazwy opisują cel.
3. **Zaprojektuj strukturę pośrednią**, np. rekord `PickingPlan(SortedMap<String, List<PickItem>> zones, int pieces)`. Wyodrębnij pierwszą pętlę do `plan(items)`, która go zwraca.
   **Dlaczego:** faza 1 kończy się danymi, a nie tekstem. Bez tego druga faza nadal musiałaby znać surowe pozycje.
4. **Wyodrębnij drukowanie do fazy 2**, np. `PickingPlanText.render(orderId, plan)`. `print` składa się teraz z jednego zdania: `render(orderId, plan(items))`.
   **Dlaczego:** etykieta dla skanera to teraz nowa faza 2 obok, a faza 1 zostaje nietknięta.

## Na co uważać

- **Kopiuj pętlę dosłownie.** `List.copyOf(items)` albo `items.stream().filter(...)` bez filtra `null` zmienia obsługę pozycji `null`. Łapie to `nullItemIsSkipped`.
- **Nie sortuj listy klienta.** Kuszące jest `items.sort(comparing(PickItem::zone))`, a potem grupowanie sąsiadów. Zmienia to dane wywołującego, a dla `List.of(...)` rzuca wyjątek. Łapie to `callerListIsNotModified`.
- **Kolejność w strefie to kolejność z zamówienia.** Sortowanie po SKU w strefie wygląda porządnie, ale zmienia wydruk. Łapie to `exactText`.
- **Pusty wydruk nie ma linii „SZTUK”.** Faza 2 musi rozpoznać pusty plan. Łapie to `emptySlip`.
- **Bez jednolinijkowców.** `printHeader()`, `printZoneLine()`, `printFooter()` po jednej linii każdy rozproszyłyby drukowanie bez zysku.

## Gotowe, gdy

- `StartTest` (na Twoim kodzie) i `SolutionTest` są zielone.
- `print` ma jedną linię i wywołuje dwie fazy.
- Faza 2 nie używa `PickItem.zone()` do grupowania ani nie odsiewa pozycji. Dostaje gotowy plan.

## Rozwiązanie

Rozwiązanie jest w pliku `solution/PackingSlipPrinter.java`. `PickingPlan` i `PickingPlanText` to klasy zagnieżdżone, żeby rozwiązanie mieściło się w jednym pliku. W projekcie byłyby osobnymi klasami pakietu. Zwróć uwagę, że faza 1 to ta sama pętla co w start (indeks zamieniono na `for-each`, a `get`/`put` na `computeIfAbsent`), z nazwanymi warunkami. Nie zamieniono jej na strumień z `Collectors.groupingBy`, bo to byłaby osobna zmiana z innym rodzajem mapy.
