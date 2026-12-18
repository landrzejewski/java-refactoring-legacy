# Moduł 6, scena s03. Replace Type Code with Class - format seansu jako typ

**Technika:** Replace Type Code with Class, Change Signature, Move Method, Extract Class · **Slajd:** 6.3
**Kod:** `start/ScreeningCsv.java` · **Test:** `scripts/warsztat.sh test m6/s03` (albo ⌃R w IntelliJ na `S03EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s03”

## Teoria

Kod typu (type code) to liczba albo napis, którego wartości oznaczają kategorie z dziedziny, np. format seansu zapisany jako `1`, `2`, `3`. To odmiana obsesji typów prostych: kompilator nie odróżnia formatu od liczby miejsc, więc przyjmie `7` i nie zauważy zamienionych argumentów. Wiedza o kodach (nazwy, ceny, reguły) rozchodzi się po metodach, które je sprawdzają.

Replace Type Code with Class zastępuje kod własnym typem, którego wartościami są tylko dopuszczalne kategorie. Dla małego, zamkniętego zbioru znanego w czasie kompilacji w Javie wystarcza `enum`. Klasę z prywatnym konstruktorem wybiera się, gdy wartości pochodzą z konfiguracji, mają aliasy albo kody zewnętrzne. Nowy typ nie oznacza automatycznie hierarchii podklas: jeśli formaty różnią się tylko danymi, wystarczą pola stałych.

Kod z zewnątrz tłumaczy się na typ **raz**, na granicy (przy odczycie danych). Zapis trwały musi zostać stabilny: nigdy `ordinal()` (zmienia się po dopisaniu stałej w środku listy) ani `name()`/`toString()` (zmiana nazwy w kodzie staje się migracją danych), tylko jawnie nadany kod.

Cena: nowy typ i tłumaczenie na granicy. Przy kodzie używanym w jednym miejscu, bez reguł, zysk jest niewielki.

## Sytuacja

`ScreeningCsv.describe("Diuna;3")` czyta wiersz CSV, w którym format to surowy `int` (1=2D, 2=3D, 3=IMAX). Wiedza o formacie jest w trzech metodach prywatnych: `label` i `basePrice` mają własne `switch` z własnym `default`, a `needsGlasses` w ogóle nie waliduje kodu:

```java
private boolean needsGlasses(int formatCode) {
    return formatCode == FORMAT_3D;   // dla 7 odpowie "nie"
}
```

Dziś ratuje ją tylko to, że `label` jest wołane wcześniej i rzuca wyjątek. Plik CSV musi dalej zawierać tę samą liczbę (`Diuna;3`) - to granica trwałości.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s03 0 1` (0 = start).

1. **Nowy typ i konwersja na granicy (`step1`).** Powstaje `enum Format { TWO_D(1), THREE_D(2), IMAX(3) }` z polem `code` i `fromCode(int)`, które rzuca ten sam wyjątek, co start. `describe` zamienia liczbę na `Format` zaraz po odczycie, a metody prywatne przyjmują `Format` (Change Signature); ich `switch` tracą `default`, a stałe `FORMAT_*` znikają.
   **Dlaczego:** od tej linii dalej kod operuje na typie, którego wartości są zawsze poprawne. Kompletność `switch` po enumie sprawdza kompilator. Do CSV nadal trafia ta sama liczba (`format.code()`).
2. **Zachowanie do typu (`step2`).** Każda stała `Format` dostaje w konstruktorze etykietę, cenę bazową i informację o okularach, a `describe` pyta obiekt: `format.label()`, `format.basePrice()`, `format.requiresGlasses()` (Move Method). Metody prywatne znikają, jednolinijkowe `toCsv` wchłania `describe` (Inline Method).
   **Dlaczego:** klient pyta obiekt zamiast sprawdzać, czym on jest. Nowy format to jedna linia z kompletem danych - kompilator nie pozwoli pominąć ceny ani kodu.
3. **Mapper na granicy trwałości (`step3`).** Nowa klasa `FormatCodes` (Extract Class) przejmuje `fromCode` i `toCode` z mapą kodów 1, 2, 3. `Format` traci pole `code`.
   **Dlaczego:** typ domenowy opisuje pojęcie kina i nie zmieni się, gdy baza przejdzie na inny zapis (np. kody tekstowe). Zmieni się wtedy tylko mapper, który przez okres przejściowy może czytać oba zapisy. Sama zmiana zapisu to osobna decyzja.

## Na co uważać

- Zapis `ordinal()` do bazy: dodanie stałej w środku enuma przestawi znaczenie zapisanych danych. `S03SolutionTest` sprawdza, że kod IMAX (3) to nie jego `ordinal()` (2).
- Krok 3 ma koszt: mapa w `FormatCodes` nie jest sprawdzana przez kompilator. Nowa stała `Format` bez wpisu da `NullPointerException` w `toCode`; przypomni o tym test round-trip. W kroku 2 konstruktor enuma wymuszał kod. Dlatego krok 3 ma sens, gdy zapis trwały naprawdę może się zmienić; przy jednym stabilnym zapisie wystarczy stan po kroku 2.
- Komunikat „unknown format code” to też zachowanie (logi, monitoring) - nie zmieniaj go przy okazji.
- `Format.valueOf("IMAX")` zamiast mapowania kodu wiąże dane z nazwą stałej w kodzie.

## Testy

- `S03EquivalenceTest` - dla `start` i trzech kroków: 2D, 3D, IMAX ze spacją przed kodem, nieznany kod 7, kod 0 (wartość, którą błędne mapowanie po `ordinal()` przyjęłoby jako 2D) i kod, który nie jest liczbą. Każdy wynik zawiera zapis zwrotny do CSV, więc test pilnuje, że do pliku trafia ta sama liczba.
- `S03SolutionTest` - kod trwały to nie `ordinal()`, a każdy format przechodzi tam i z powrotem przez `FormatCodes`.

## Efekt

Poza `FormatCodes` żaden kod nie operuje na liczbach 1, 2, 3, a zapis CSV jest bez zmian. `Format` zna etykietę, cenę i okulary, więc nowy format to jedna stała z danymi i jeden wpis w mapperze.
