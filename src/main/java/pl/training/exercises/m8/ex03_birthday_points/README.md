# m8/ex03 – Podwójne punkty w miesiącu urodzin: przygotowanie, potem reguła

**Do sceny:** m8/s03 · **Slajdy:** 8.3 (Refaktoryzacja przygotowawcza · Commity o jednej intencji · Przegląd kodu przy refaktoryzacji)
**Technika:** refaktoryzacja przygotowawcza (Beck), dwa kapelusze, Change Function Declaration (Add Parameter)
**Kod:** `start/LoyaltyProgram.java`, `start/PointsRule.java` · kontrakt (nie zmieniaj): `LoyaltyPoints`, `Customer`, `LoyaltyProgram.create(Clock)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m8.ex03_birthday_points.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Program lojalnościowy daje 1 punkt za każde pełne 10 zł, a stałym klientom podwójnie. Właściciel programu chce podwójnych punktów w miesiącu urodzin klienta. Decyzje właściciela:

- premie się nie sumują;
- klient bez daty urodzenia dostaje zwykłe punkty.

`PointsRule.points(amount, regular)` nie zna ani daty urodzenia, ani daty zakupu. Zegar dociera do fabryki, ale nikt go nie używa.

## Zadanie

Wprowadź regułę w trzech commitach o jednej intencji i napisz opis zmiany do przeglądu, który odpowiada na pięć pytań ze slajdu: po co, zakres, zachowane zachowanie, dowód, wdrożenie i wycofanie.

## Kroki

1. **Commit 1 (przygotowanie):** `PointsRule.points` dostaje datę urodzenia (`customer.birthDate()`). Reguła jej jeszcze nie używa. `StartTest` bez zmian.
   **Dlaczego:** zmiana struktury bez zmiany zachowania. Dowodem są niezmienione testy.
2. **Commit 2 (przygotowanie):** `LoyaltyProgram` trzyma zegar i przekazuje `LocalDate.now(clock)` jako datę zakupu.
   **Dlaczego:** strefa czasowa należy do zegara, a reguła dostaje gotową datę i nie zależy od czasu systemowego.
3. **Commit 3 (funkcja):** podwójne punkty w miesiącu urodzin i nowe testy.
   **Dlaczego:** to zmiana zachowania. Recenzent ocenia ją według innego kryterium niż commity 1–2.
4. **Opis zmiany:** pięć odpowiedzi, wzór w `m8/s03_preparatory/README.md`.

## Na co uważać

- **Mnożenie kwoty zamiast punktów.** `floor(15 × 2 / 10) = 3`, a reguła mówi `floor(15 / 10) × 2 = 2`. Łapią to `regularDoublesPointsNotAmount` i `SolutionTest.birthdayMonthDoublesPoints`. To typowa „niewinna” zmiana zaokrąglenia, której recenzent szuka w refaktoryzacji.
- **`NullPointerException` dla klienta bez daty urodzenia.** Łapie to `customerWithoutBirthDate`.
- **Data zakupu w UTC.** 1 grudnia o 00:30 w Warszawie to jeszcze 30 listopada w UTC. Łapie to `SolutionTest.monthBoundaryInLocalTime`.
- **Sumowanie premii.** Stały klient w miesiącu urodzin dostałby ×4. Łapie to `bonusesDoNotStack`.
- **Budowanie daty urodzin w bieżącym roku** (`LocalDate.of(rok, miesiąc, dzień)`) zamiast porównania samych miesięcy. Dla urodzonych 29 lutego w roku nieprzestępnym kończy się to wyjątkiem `DateTimeException`. Łapie to `leapDayBirthday`.

## Gotowe, gdy

- Po commitach 1 i 2 `StartTest` jest zielony bez żadnej zmiany w testach.
- Po commicie 3 twój kod przechodzi testy `SolutionTest`.
- Każdy commit ma jedną intencję i własny dowód poprawności. Opis zmiany odpowiada na pięć pytań.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Nowa reguła to jedna metoda `isBirthdayMonth` i jeden warunek. Cała reszta to przygotowanie.
