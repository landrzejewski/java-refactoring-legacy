# m2/ex02 – Podwójne punkty w weekend: pełny cykl dwóch kapeluszy

**Do sceny:** m2/s02 · **Slajdy:** 2.2
**Technika:** refaktoryzacja przygotowawcza (Extract Method), czerwony test, funkcja, porządki – cykl z dwoma kapeluszami (Beck, Fowler)
**Kod:** `start/LoyaltyPoints.java` · kontrakt (nie zmieniaj): `Loyalty`, konstruktor `LoyaltyPoints()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m2.ex02_loyalty_weekend.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Program lojalnościowy przyznaje 1 punkt za każde pełne 10 zł. 11 listopada punkty są potrójne, a stały klient dostaje je podwójnie. Cała reguła siedzi w jednej metodzie z nazwami `d`, `reg`, `p` i liczbami wpisanymi wprost.

Marketing chce nowej kampanii: **w sobotę i niedzielę punkty podwójne**. Kampanie się nie sumują: 11 listopada w sobotę to nadal ×3, a nie ×6. Mnożnik stałego klienta działa jak dotąd, na końcu.

## Zadanie

Wprowadź regułę weekendową w czterech etapach cyklu (slajd „Cykl pracy z dwoma kapeluszami”). Każdy etap zapisz jako osobny commit. Nie zmieniaj kontraktu ani istniejących testów w etapach refaktoryzacji.

## Kroki

1. **Znany stan wyjściowy.** Uruchom `StartTest`: wszystko jest zielone. Zrób commit (albo zapamiętaj stan).
   **Dlaczego:** tylko wtedy czerwony test w kolejnym kroku ma jedno znaczenie.
2. **Kapelusz refaktoryzacji (commit `refactor:`).** Nadaj nazwy (`amount`, `orderDate`, `regularCustomer`), potem Extract Method: `basePoints(amount)` i `campaignMultiplier(orderDate)`, na razie zwracający 3 albo 1. Testy uruchamiasz po każdym ruchu i nie zmieniasz ich.
   **Dlaczego:** reguła weekendowa ma mieć jedno miejsce: gałąź w `campaignMultiplier`. Bez tego dopisałbyś kolejny `if` mnożący `p`, a to prowadzi prosto do ×6.
3. **Kapelusz funkcji: czerwony test (część commitu `feat:`).** W `StartTest` nadpisz `doublesOnWeekend()` tak, żeby zwracał `true`, i uruchom testy. `weekend` ma być czerwony z komunikatem typu `expected: <20> but was: <10>`.
   **Dlaczego:** czerwony test dowodzi, że sprawdza nowe zachowanie. Test, który przechodzi od razu, niczego nie sprawdza.
4. **Kapelusz funkcji: zielony (commit `feat:` razem z testem).** Dodaj gałąź weekendową w `campaignMultiplier`, najprościej jak się da.
5. **Kapelusz refaktoryzacji: porządki (commit `refactor:`).** Wprowadź stałe dla mnożników oraz metody `isSinglesDay` i `isWeekend` (`DayOfWeek`, `Month` zamiast liczb). Testy bez zmian.
   **Dlaczego:** porządki w osobnym commicie recenzent ocenia jednym kryterium: „zachowanie bez zmian”.

## Na co uważać

- **Błąd znaleziony w trakcie.** Przy kroku 2 zauważysz, że zamówienie za 9.99 zł daje 0 pkt, a regulamin obiecuje „co najmniej 1 pkt za każde opłacone zamówienie”. **Nie naprawiaj tego.** Test `knownBug_orderBelowTenGetsZeroPoints` utrwala obecne zachowanie. Zapisz zgłoszenie dla właściciela programu lojalnościowego. Poprawka „przy okazji” zmieni wynik w commicie opisanym jako refaktoryzacja.
- **Kampanie mnożone przez siebie.** Najprostsza implementacja (`if (weekend) p = p * 2;` obok `if (11.11) p = p * 3;`) daje ×6 dla 11.11.2028, który wypada w sobotę. Łapie to `singlesDayOnWeekendIsNotStacked`. Ten test istnieje od początku, bo na start opisuje dotychczasowe zachowanie (×3).
- **Granica weekendu.** `getDayOfWeek().getValue() > 5` działa, ale `>= 5` obejmuje piątek. Łapie to `fridayIsNotWeekend`.
- **Mieszanie kapeluszy.** Jeśli w kroku 4 przy okazji zmienisz nazwy albo wyodrębnisz metody, commit `feat:` przestanie być czytelny. Wróć do ostatniego dobrego stanu i rozdziel zmiany (slajd „Pętla małych kroków”).

## Gotowe, gdy

- `StartTest` z nadpisanym `doublesOnWeekend()` i `SolutionTest` są zielone.
- Historia ma trzy commity: `refactor:` (testy bez zmian), `feat:` (nowy test i gałąź), `refactor:` (testy bez zmian).
- `knownBug_orderBelowTenGetsZeroPoints` nadal oczekuje 0, a w opisie commita albo w zgłoszeniu jest notatka dla właściciela reguły.

## Rozwiązanie

`solution/LoyaltyPoints.java` i `SolutionTest`, który nadpisuje `doublesOnWeekend()`. Zwróć uwagę na trzy rzeczy:

- Reguła „kampanie się nie sumują” jest zapisana strukturą: `campaignMultiplier` zwraca jeden mnożnik, a nie mnoży kolejnych.
- Mnożnik stałego klienta został poza `campaignMultiplier`, bo nie jest kampanią.
- Javadoc klasy wymienia trzy commity i znany błąd, który świadomie zostawiono.
