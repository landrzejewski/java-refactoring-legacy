# Moduł 3, scena s04. DRY w testach i niezależna wyrocznia

**Technika:** DAMP (nazwane przykłady), Extract Method, Change Signature, Safe Delete · **Slajd:** 3.1 (Zasada DRY: obejmuje także testy)
**Kod:** `start/TicketPriceSpecs.java` (sprawdza stabilne `Tariff` i `TicketPrice`) · **Test:** `scripts/warsztat.sh test m3/s04` (albo ⌃R w IntelliJ na `S04SpecsTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s04”

## Teoria

Hunt i Thomas zaznaczają, że DRY obejmuje także testy. W testach warto współdzielić fabryki danych, przygotowanie obiektów i format komunikatów. Jest jednak jedna rzecz, której test nie może dzielić z kodem produkcyjnym: wiedza o tym, jaki wynik jest poprawny. Test, który liczy oczekiwaną wartość tym samym algorytmem co produkcja, nie jest niezależną wyrocznią. Gdy algorytm ma błąd, oczekiwanie ma ten sam błąd i test przechodzi.

DAMP (Descriptive And Meaningful Phrases) to druga strona medalu: przypadek testowy ma się czytać jak zdanie z regulaminu, nawet kosztem pewnego powtórzenia. „Student na porannym 3D płaci 19.00” mówi więcej niż „3D S 11”.

Cena: jawne kwoty w testach trzeba przeliczyć ręcznie przy zmianie cennika. To nie wada, tylko właśnie ta chwila, w której ktoś świadomie potwierdza nową regułę.

## Sytuacja

Kod produkcyjny sceny (`Tariff`, `TicketPrice`) jest stabilny. Refaktoryzujemy specyfikację `TicketPriceSpecs` (w projekcie byłaby to klasa testowa JUnit, tu leży w `main`, żeby działał mechanizm start/stepN). Metoda `run` zwraca listę niespełnionych przypadków.

W `start` specyfikacja jest „maksymalnie DRY”:

```java
private static final List<String> SPECS = List.of("IMAX N 20", "3D S 11", "2D E 18", "2D C 10");
...
BigDecimal base = price.tariff().basePrices().get(p[0]);
BigDecimal expected = base.subtract(discount)
        .subtract(start.getHour() < 12 ? new BigDecimal("5.00") : BigDecimal.ZERO);
```

Przypadki trzeba rozszyfrować, komunikat o błędzie to sam szyfr, a oczekiwana cena pochodzi z tej samej taryfy, którą test ma sprawdzić. Z taryfą, w której zniżka studencka wynosi 20% zamiast 25%, specyfikacja nadal jest zielona.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s04 0 1` (0 = start).

1. **DAMP i Extract Method (`step1`).** Pętlę po napisach zastępują cztery nazwane wywołania `check` z jawnym formatem, typem biletu i godziną. Wyliczenie oczekiwania trafia do metody `expectedFromTariff`. `check` sam dopisuje komunikat z nazwą przypadku i obiema kwotami.
   **Dlaczego:** przypadki czyta się jak regulamin, a wydzielona metoda pokazuje wprost, że test powtarza algorytm produkcyjny. Wyrocznia nadal nie jest niezależna, i to celowo widać w teście.
2. **Jawna oczekiwana wartość (`step2`).** `check` dostaje parametr `expected` (Change Signature), w wywołaniach wpisujemy kwoty policzone ręcznie: 40.00, 19.00, 17.50, 10.00. `expectedFromTariff` usuwamy (Safe Delete).
   **Dlaczego:** oczekiwanie nie zależy już od sprawdzanego kodu. Wspólny helper `check` zostaje, bo to dobre DRY w testach.

Kwoty policzone ręcznie: IMAX normalny wieczorem 40.00; 3D student rano 32.00 - 25% = 24.00, minus 5.00 = 19.00; 2D senior wieczorem 25.00 - 30% = 17.50; 2D dziecko rano 25.00 - 40% = 15.00, minus 5.00 = 10.00.

## Na co uważać

- „Test sprawdza, czy kod robi to, co robi”: oczekiwanie liczone kodem produkcyjnym albo jego kopią.
- Przesadne DRY w testach: jeden parametryzowany helper z szyfrem zamiast czytelnych przykładów.
- Odwrotna skrajność: kopiowanie całego przygotowania danych w każdym teście zamiast wspólnej fabryki.
- Pułapki z kroku 1 nie da się sprawdzić na `start`, który edytujesz na żywo. Dlatego test pokazuje ją na kopii w `step1`.

## Testy

- `S04SpecsTest.everyVersionAcceptsCorrectTariff` - start i oba kroki zwracają pustą listę dla taryfy zgodnej z regulaminem.
- `S04SpecsTest.step1IsReadableButStillBlindToTheBug` - z błędną zniżką studencką (20%) krok 1 nadal nic nie zgłasza. To dokumentacja pułapki, a nie wymaganie.
- `S04SpecsTest.step2CatchesBrokenStudentDiscount` - krok 2 zgłasza dokładnie jeden przypadek: `student na porannym 3D: oczekiwano 19.00, jest 20.60`.

## Efekt

Każdy przypadek czyta się jak zdanie z regulaminu, a oczekiwanie pochodzi z regulaminu, nie z taryfy. Specyfikacja łapie błędną zniżkę i mówi, który przypadek, jaka kwota oczekiwana i jaka faktyczna. Przy zmianie cennika kwoty w przykładach trzeba przeliczyć ręcznie, i to jest zamierzone.
