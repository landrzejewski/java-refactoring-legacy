# m7/ex07 – Nadawanie paczek: cztery poziomy `if` i licznik na końcu

**Do sceny:** m7/s07 · **Slajdy:** 7.7
**Technika:** Replace Nested Conditional with Guard Clauses (Fowler), Extract Method, prawa De Morgana, Invert If Condition
**Kod:** `start/ParcelDispatcher.java` · kontrakt (nie zmieniaj): `Parcel`, `DispatchResult`, `CarrierDirectory`, `Metrics`, konstruktor `ParcelDispatcher(CarrierDirectory, Metrics)` i metoda `dispatch(Parcel)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex07_parcel_dispatcher.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Magazyn nadaje paczki przez `ParcelDispatcher.dispatch(parcel)`. Metoda sprawdza po kolei:

1. czy paczka istnieje;
2. czy ma kod pocztowy (`!= null && !isBlank()`);
3. czy waży najwyżej 30 kg;
4. czy jakiś przewoźnik obsługuje kod.

Każdy warunek otwiera nowy poziom `if`. Na końcu metody `metrics.increment("dispatch." + wynik)` zasila panel operacyjny.

Logistyka chce dodać regułę „paczki gabarytowe tylko przez wybranego przewoźnika”. W tej strukturze trzeba ustalić, który `else` należy do którego `if`, zanim w ogóle znajdzie się miejsce na nowy warunek.

## Zadanie

Zamień zagnieżdżone warunki na klauzule strażnicze. Wynik, licznik, kolejność zapytań do katalogu przewoźników i przypisanie przewoźnika zostają bez zmian.

## Kroki

1. **Wyodrębnij całe drzewo warunków do `decide(parcel)`**, a `metrics.increment(...)` zostaw w `dispatch`.
   **Dlaczego:** licznik wykonuje się dla każdego wyniku. Wczesny `return` w metodzie, która sama go zwiększa, pominąłby go.
2. **Odwróć `parcel != null`** w strażnika `if (parcel == null) return NO_PARCEL;`. Uruchom testy.
   **Dlaczego:** zaczynamy od zewnętrznego warunku i odwracamy po jednym.
3. **Odwróć warunek adresu prawem De Morgana:** `!(kod != null && !kod.isBlank())` to `kod == null || kod.isBlank()`. Uruchom testy.
   **Dlaczego:** to warunek złożony. Pomyłka w zaprzeczeniu kończy się NPE albo przepuszczeniem pustego kodu.
4. **Odwróć warunek wagi** (`<=` na `>`), najlepiej przez Invert If Condition w IDE. Potem warunek przewoźnika. Usuń zmienną wyniku.
   **Dlaczego:** operator przeciwny do `<=` to `>`. Na końcu `decide` zostaje ścieżka podstawowa: przypisz przewoźnika i zwróć `DISPATCHED`.

## Na co uważać

- **Licznik dla każdego wyniku.** Spłaszczanie bezpośrednio w `dispatch` gubi `no_parcel`, `missing_address` i `too_heavy` w panelu. Łapie to `everyResultIsCounted`.
- **Kolejność strażników.** Paczka bez adresu i za ciężka dostaje `MISSING_ADDRESS`. Łapie to `missingAddressWinsOverWeight`.
- **Sprawdzenie przewoźnika przed wagą** to też zmiana zachowania: katalog jest pytany o paczki, których i tak się nie nada. To zapytanie do zewnętrznego systemu. Łapie to `tooHeavyParcelIsNotLookedUp`.
- **`>=` zamiast `>`.** Paczka ważąca dokładnie 30 kg przestaje być nadawana. Łapie to `weightLimitIsInclusive`.
- **De Morgan.** `kod == null && kod.isBlank()` rzuca NPE dla `null` i przepuszcza kod z samych spacji. Łapie to `missingAddress`.

## Gotowe, gdy

- `StartTest` (na Twoim kodzie) i `SolutionTest` są zielone.
- Najgłębsze wcięcie w `decide` to jeden poziom.
- `dispatch` ma trzy linie: decyzja, licznik, zwrot wyniku.

## Rozwiązanie

Rozwiązanie jest w pliku `solution/ParcelDispatcher.java`. Zwróć uwagę na komentarz z prawem De Morgana przy strażniku adresu. Przy pięciu wynikach strażnicy wystarczą. Gdyby reguł nadawania przybywało, a każda miała własnego przewoźnika i własne limity, lepsza byłaby tabela reguł albo polimorfizm (część 6).
