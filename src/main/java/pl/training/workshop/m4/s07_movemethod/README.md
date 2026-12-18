# Moduł 4, scena s07. Move Method - Feature Envy i pułapka przeciążenia

**Technika:** Move Method (Move Function), Rename · **Slajd:** 4.5
**Kod:** `start/BookingPrinter.java`, `start/Screening.java` · **Test:** `scripts/warsztat.sh test m4/s07` (albo ⌃R w IntelliJ na `S07EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s07”

## Teoria

Feature Envy (zazdrość o dane) to zapach: metoda korzysta z danych innego obiektu częściej niż z danych własnej klasy. Zasada Information Expert mówi, że zadanie należy dać klasie, która ma potrzebne informacje. Move Method (F6) przenosi metodę tam, gdzie są jej dane: w nowym miejscu odwołania do obcego obiektu stają się odwołaniami do własnych pól, a stara metoda znika albo zostaje jako delegat.

Feature Envy to sygnał do przemyślenia, a nie nakaz. Metoda, która koordynuje pracę kilku obiektów (tu: składa wydruk z rezerwacji i seansu), nie należy do żadnego z nich i może zostać na miejscu.

Przeniesienie zmienia kontekst typów: inne pola, inne nazwy, inne przeciążenia w zasięgu. Zmiana typu parametru „przy okazji” (np. `Integer` na `int`, bo w nowej klasie wszystko jest `int`) może po cichu wybrać inną metodę.

## Sytuacja

`BookingPrinter` drukuje rezerwację. Dwie z jego metod używają wyłącznie danych `Screening`:

```java
private String screeningLine(Screening s) {
    String format = switch (s.format()) { ... };
    return s.title() + " (" + format + "), sala " + s.hall() + ", " + ...;
}

private List<Integer> remainingSeats(Screening s, Integer seat) {
    List<Integer> free = new ArrayList<>(s.freeSeats());
    free.remove(seat);       // Integer: remove(Object), czyli usuń miejsce o tym numerze
    return free;
}
```

`Screening` jest sam rekordem z danymi. Każdy, kto chce opisać seans albo policzyć wolne miejsca, musi przejść przez drukarkę rezerwacji albo skopiować kod.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s07 0 1` (0 = start).

1. **Move Method dla opisu seansu (`step1`).** `screeningLine` przechodzi do `Screening` jako `headline()`. Parametr `s` znika, zmienna lokalna `format` zmienia nazwę na `formatName`, żeby nie myliła się z polem. `print` woła `booking.screening().headline()`.
   **Dlaczego:** metoda czyta tylko dane seansu, więc seans jest jej naturalnym właścicielem, a nazwa `headline` pasuje do nowego miejsca.
2. **Move Method dla wolnych miejsc (`step2`).** `remainingSeats` przechodzi do `Screening` jako `freeSeatsWithout(Integer seat)`. Typ parametru zostaje `Integer`, a powód jest zapisany w Javadoc.
   **Dlaczego:** po przeniesieniu kusi, żeby zmienić `Integer` na `int` (pozostałe liczby w `Screening` to `int`). Wtedy `free.remove(seat)` wybrałoby `remove(int index)`: przy miejscu 1 zostałoby `[1, 3, 4, 5]`, a przy miejscu 8 poleciałby `IndexOutOfBoundsException`.

## Na co uważać

- Zmiana typu parametru przy przenoszeniu (`Integer` na `int`, `List` na `Collection`, `long` na `int`) może wybrać inne przeciążenie, a kod dalej się kompiluje.
- Jeden przypadek testowy to za mało: rezerwacja miejsca 2 na pozycji 2 daje ten sam wynik dla `remove(int)` i `remove(Object)`. Test ma też przypadki, w których numer różni się od indeksu.
- Metoda nadpisywana w podklasach: nadpisania zostają w starym miejscu i przestają działać.
- `synchronized` na przeniesionej metodzie blokuje teraz inny obiekt.
- Publiczna metoda przeniesiona bez delegatu w starym miejscu psuje klientów spoza projektu.

## Testy

- `S07EquivalenceTest` - ten sam wydruk po każdym kroku dla trzech rezerwacji: miejsce 1 (wartość różna od indeksu), miejsce 8 (indeks nie istnieje) i miejsce 2 na pozycji 2 (przypadek, który nie odróżnia przeciążeń).
- `S07OverloadTrapTest` - pokazuje oba skutki pułapki: wersja z `Integer` usuwa miejsce o numerze, wersja z `int` usuwa element o indeksie albo rzuca `IndexOutOfBoundsException`.

## Efekt

W `step2` `Screening` ma zachowanie, które dotyczy tylko jego danych (`headline`, `freeSeatsWithout`), a `BookingPrinter` tylko składa wydruk z kilku obiektów. `print` zostaje tam, gdzie jest, bo jej zadaniem jest koordynacja.
