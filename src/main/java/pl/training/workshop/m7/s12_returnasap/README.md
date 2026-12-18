# Moduł 7, scena s12. Return ASAP - wyszukiwanie wolnego miejsca

**Technika:** Replace Nested Conditional with Guard Clauses, Return ASAP (usunięcie zmiennej wyniku i flagi pętli) · **Slajd:** 7.13
**Kod:** `start/SeatFinder.java` · **Test:** `scripts/warsztat.sh test m7/s12` (albo ⌃R w IntelliJ na `S12EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s12”

## Teoria

Metody pisane według zasady jednego wyjścia trzymają wynik w zmiennej, ustawianej w różnych miejscach i zwracanej na końcu, a pętle wyszukujące mają dodatkową flagę, która kończy szukanie. Żeby ustalić wynik, czytelnik śledzi każde przypisanie do końca metody, a warunek pętli łączy dwie niezależne informacje: czy są jeszcze elementy i czy wynik już znaleziono.

**Return ASAP** kończy metodę `return` w miejscu, w którym wynik jest ostateczny. Znikają zmienna wyniku i flaga, a czytelnik wie, że po tej instrukcji nic już wyniku nie zmieni. To rozszerzenie klauzul strażniczych (scena s07) na ścieżkę sukcesu i na pętle.

Ograniczenie: instrukcje, które wykonywały się dla każdego wyniku, nie mogą zostać pominięte. Licznik zwiększamy przed `return`, a czynności po pętli (log, zwolnienie blokady) przenosimy do `finally` albo do metody wywołującej. Zamiana pętli na strumień to osobna zmiana, bo zmienia sposób przechodzenia po kolekcji.

## Sytuacja

`SeatFinder` ma dwie metody w stylu jednego wyjścia. `seatClass` niesie `result` przez trzy poziomy `if`, a `firstFree` szuka z flagą:

```java
while (!found && index < seats.size()) {
    Seat seat = seats.get(index);
    inspected++;
    if (seat.row() >= minRow && !seat.taken()) {
        result = seat.label();
        found = true;
    }
    index++;
}
return Optional.ofNullable(result);
```

Licznik `inspected` (metryka dla działu IT) zwiększa się także dla miejsca, które okazało się wynikiem. Mniej widoczne: `Optional.ofNullable` sprawia, że miejsce bez etykiety daje pusty wynik, a nie wyjątek.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s12 0 1` (0 = start).

1. **Guard clauses (`step1`).** W `seatClass` brak miejsca i zajęte miejsce zwracają od razu, `result` znika. W `firstFree` otaczający `if (seats != null)` staje się strażnikiem na początku.
   **Dlaczego:** przypadki kończące są na górze, reszta metody nie ma wcięć. Pętla zostaje na krok 2.
2. **Return ASAP w pętli (`step2`).** Znalezione miejsce zwracamy od razu: `return Optional.ofNullable(seat.label())`. Znikają `result` i `found`, `while` staje się `for` z indeksem, po pętli `return Optional.empty()`.
   **Dlaczego:** wynik jest zwracany tam, gdzie jest ostateczny. `inspected++` stoi przed `return`, a lista nadal jest czytana przez `size()` i `get(index)`.

## Na co uważać

- `return` przed `inspected++`: licznik różni się o jeden (test "pierwsze wolne VIP po zajetym" oczekuje 3).
- `Optional.of(seat.label())` zamiast `Optional.ofNullable(...)`: dla miejsca bez etykiety rzuca `NullPointerException`, a start zwracał pusty wynik.
- "Przy okazji" zamiana na `stream().filter().findFirst()`: inny sposób iteracji, trudniej zachować licznik, inne zachowanie dla `null` w liście.
- `return` w `try` nadal uruchamia `finally`, a `return` w `finally` może zastąpić wynik.

## Testy

- `S12EquivalenceTest` - start i oba kroki dają ten sam wynik `firstFree`, ten sam licznik `inspected` i te same klasy miejsc dla: pierwszego wolnego VIP po zajętym, pierwszego miejsca od razu, braku pasującego miejsca (przejrzane wszystkie), listy null i miejsca bez etykiety (pusty wynik, sprawdzono 1).

## Efekt

`step2/SeatFinder` nie ma flag ani zmiennych wyniku, a każde `return` mówi wprost, kiedy metoda kończy pracę. Licznik i obsługa miejsca bez etykiety działają jak w start.
