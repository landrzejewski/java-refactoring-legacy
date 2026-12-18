# Moduł 7, scena s14. Refaktoryzacja a zmiana kontraktu - zwrot na BigDecimal

**Technika:** Extract Method (czysta refaktoryzacja) kontra zmiana typu i zaokrąglenia (zmiana kontraktu) · **Slajdy:** 2.1, 7 („Zmiany zachowania ukryte w porządkowaniu”)
**Kod:** `start/RefundCalculator.java` · **Test:** `scripts/warsztat.sh test m7/s14` (albo ⌃R w IntelliJ na `S14ContractTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s14”

## Teoria

Refaktoryzacja nie zmienia zachowania obserwowalnego. Kryterium jest jedno: klient kodu nie widzi żadnej różnicy, której wcześniej z nim nie uzgodniono. O tym, czy zmiana jest refaktoryzacją, decyduje jej skutek, a nie narzędzie: polecenie z menu "Refactor" może zmienić zachowanie, a ręczna edycja może je zachować.

**Kontrakt** to ta część zachowania, na której polegają klienci, i nie kończy się na dokumentacji (prawo Hyruma). Należą do niego wynik, typ i moment wyjątku, efekty uboczne i ich kolejność, a także **format** danych wyjściowych. Zamiana `double` na `BigDecimal` wygląda na porządki, ale zwykle zmienia część wyników o grosz. Może być pożądana, ale nie jest refaktoryzacją.

Reguła pracy: zmiana struktury i zmiana kontraktu to odrębne czynności i odrębne commity. Zamierzona zmiana kontraktu trafia do repozytorium razem z testem, który opisuje nowe oczekiwanie, i z decyzją, kto ją zatwierdził.

## Sytuacja

`RefundCalculator.refund(ticketsPaid, minutesBeforeStart)` liczy zwrot: 24 godziny przed seansem lub wcześniej 100%, później 50%, po starcie 0%, minus 3.00, nie poniżej zera.

```java
refund = refund - 3.00;
if (refund < 0) {
    refund = 0;
}
refund = Math.round(refund * 100) / 100.0;
return String.format(Locale.ROOT, "%.2f", refund);
```

Arytmetyka, zaokrąglenie i format są takie jak w starym `CinemaManager.cancel()`. Na `double` kwota 64.35 anulowana 2 godziny przed seansem daje 29.17, choć "na papierze" to 29.175. Kontraktem jest też format: zawsze dwa miejsca po przecinku, także "0.00".

Jedno uproszczenie względem legacy: czas przed seansem przychodzi tu jako pełne minuty. Legacy porównuje dokładne chwile, więc anulowanie 30 sekund przed seansem daje tam 50%, a tutaj, przy `minutesBeforeStart = 0`, zwrot 0.00. Granica 24 godzin działa tak samo. Scena dotyczy typu pieniędzy, nie czasu, więc tej różnicy nie modeluje.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s14 0 1` (0 = start).

1. **Czysta refaktoryzacja (`step1`).** Wybór udziału (0, 1.0 albo 0.5) trafia do `share()`, a `refund` liczy jedno wyrażenie `ticketsPaid * share(...) - 3.00`. Nadal `double`.
   **Dlaczego:** `x * 1.0 == x`, a `x * 0.5` to to samo działanie co w start, więc wynik jest identyczny co do bitu. To jest refaktoryzacja.
2. **"Przy okazji" double na BigDecimal (`step2`).** Cały rachunek na `BigDecimal`, `setScale(2, HALF_UP)` przed `max(ZERO)`, wynik przez `toPlainString()`.
   **Dlaczego pokazujemy:** krok wygląda na porządki, a zmienia dwie rzeczy naraz: 29.17 staje się 29.18 (dokładna połówka, HALF_UP) i zwrot po starcie drukuje się jako "0" zamiast "0.00". Ten krok nie powinien trafić do repozytorium.
3. **Świadoma decyzja (`step3`).** `max(ZERO)` przed `setScale(2)`, więc format "0.00" wraca. Różnicę groszową uzgodniono z księgowością i zatwierdzono jako zmianę kontraktu: Javadoc z decyzją, nowe oczekiwanie w teście, osobny commit.
   **Dlaczego:** różnica w groszach jest uzgodniona, różnica w formacie nie była.

## Na co uważać

- Testy tylko na "okrągłych" kwotach: `double` i `BigDecimal` dają wtedy ten sam wynik i zmiana przechodzi niezauważona.
- `new BigDecimal(double)` zamiast `BigDecimal.valueOf(double)`: binarne rozwinięcie 64.3499999... daje inny wynik zaokrąglenia.
- `BigDecimal.equals` porównuje skalę ("0" różni się od "0.00"), `compareTo` nie.
- Zmiana typu wyjątku, kolejności efektów albo formatu "bo i tak ruszamy ten kod".

## Testy

- `S14ContractTest.ordinaryRefundsNeverChange` - zwykłe przypadki (powyżej 24 h, dokładnie 24 h, poniżej 24 h, kwota z groszami) są identyczne w start i każdym kroku.
- `refactoringStepKeepsHistoricalRoundingAndFormat` - start i krok 1 dają 29.17 i "0.00".
- `byTheWayStepChangedTwoThingsAtOnce` - krok 2 zmienia zaokrąglenie (29.18) i format zera ("0").
- `deliberateStepChangesOnlyTheApprovedRounding` - krok 3 zmienia tylko zatwierdzone zaokrąglenie, format "0.00" wraca.

## Efekt

Historia zmian w `step3` to dwa czytelne commity: refaktoryzacja (krok 1) i jawna zmiana kontraktu z testem i decyzją (krok 3). Klient widzi tylko różnicę, którą z nim uzgodniono. Okres przejściowy dla zmian API pokazują sceny s06 i s10, a migrację danych moduł 8.
