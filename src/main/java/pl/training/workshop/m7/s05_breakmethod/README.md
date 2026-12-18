# Moduł 7, scena s05. Break Method - repertuar dnia

**Technika:** Break Method (seria Extract Method), Rename, Composed Method · **Slajd:** 7.5
**Kod:** `start/RepertoireBuilder.java` · **Test:** `scripts/warsztat.sh test m7/s05` (albo ⌃R w IntelliJ na `S05EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s05”

## Teoria

Zasada jednego poziomu abstrakcji (SLAP) wymaga, żeby wszystkie instrukcje metody były na tym samym poziomie szczegółowości. Metoda, która opisuje przebieg ("sprawdź, uporządkuj, wypisz"), nie powinna jednocześnie zawierać szczegółów jednego z kroków. Kent Beck nazywa taką metodę **Composed Method**: składa się z wywołań, których nazwy opisują cel kroków.

Break Method to seria małych Extract Method, po której metoda pierwotna zawiera tylko wywołania kroków. Zaczynamy od fragmentu z najmniejszą liczbą wejść i jednym wynikiem. Fragment przenosimy dosłownie, a nazwę dobieramy tak, żeby mówiła o celu, nie o sposobie. Na końcu porządkujemy nazwy zmiennych pośrednich.

Długość metody jest objawem, nie przyczyną. Gdy etapy przekazują sobie po jednej wartości, wystarczą zwykłe ekstrakcje. Gdy kilka zmiennych zmienia się w wielu etapach, potrzebny jest obiekt metody (scena s02). Gdy etapy pracują na różnych modelach danych, właściwy jest Split Phase.

## Sytuacja

`RepertoireBuilder.build` w jednej metodzie:

- kontroluje wejście (null w liście daje `IllegalArgumentException`) i robi kopię,
- porządkuje seanse: pomija odwołane, sortuje po godzinie i tytule,
- skleja tekst repertuaru, z wierszem "brak seansow" dla pustej listy.

Żeby zobaczyć, co robi metoda, trzeba przeczytać, jak robi każdą z tych rzeczy. Przy zmianie formatu wiersza łatwo "przy okazji" posortować listę klienta zamiast kopii albo zamienić pętlę kopiującą na `List.copyOf`, co zmienia wyjątek dla null.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s05 0 1` (0 = start).

1. **Extract Method - kontrola wejścia (`step1`).** Pętla kopiująca z kontrolą null trafia do `validateAndCopy()`.
   **Dlaczego:** to fragment z jednym wejściem (lista klienta) i jednym wynikiem (kopia). Przeniesiony dosłownie, więc wyjątek ma ten sam typ i komunikat.
2. **Extract Method - porządkowanie (`step2`).** Filtrowanie odwołanych i sortowanie trafiają do `order()`.
   **Dlaczego:** znowu jedno wejście i jeden wynik. Sortujemy nową listę, więc lista klienta zostaje nietknięta.
3. **Extract Method - renderowanie i Rename (`step3`).** Budowanie tekstu trafia do `render()`, a zmienne w `build()` dostają nazwy mówiące o stanie danych: `copy` -> `validated`, `active` -> `ordered`.
   **Dlaczego:** `build()` ma trzy linie na jednym poziomie abstrakcji: sprawdź, uporządkuj, wypisz.

## Na co uważać

- `List.copyOf(screenings)` zamiast pętli: dla null rzuca `NullPointerException` zamiast `IllegalArgumentException("screening must not be null")`.
- Sortowanie listy wejściowej zamiast kopii (aliasowanie): klient zobaczy zmienioną kolejność swojej listy.
- Ekstrakcja pętli z `return`, `break` albo `continue` w środku bez sprawdzenia, dokąd skacze sterowanie.
- Nazwa mówiąca o implementacji (`filterAndSortByStart`) zamiast o celu (`order`). Trudność z nazwą zwykle znaczy, że fragment obejmuje więcej niż jeden krok.

## Testy

- `S05EquivalenceTest` - start i trzy kroki dają ten sam tekst (sortowanie po godzinie i tytule, pominięty odwołany), ten sam wiersz "brak seansow" i ten sam wyjątek dla null w środku listy. Każdy przypadek sprawdza też, że lista klienta po wywołaniu jest niezmieniona.

## Efekt

`step3/RepertoireBuilder.build` czyta się jak opis algorytmu, a każdy etap ma jedno wejście i jedno wyjście. Zmiana formatu wiersza dotyka tylko `render()`. Gdyby repertuar potrzebował osobnego modelu wiersza (np. z ceną), następnym ruchem byłby Split Phase.
