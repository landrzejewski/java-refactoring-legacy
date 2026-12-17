# Moduł 7, ćwiczenie 1. Pasek wynagrodzenia z jednej metody

**Techniki:** Introduce Parameter Object, Remove Boolean Method Parameters, Extract Method Object, Break Method · **Slajdy:** 7.2, 7.5, 7.6, 7.11
**Kod:** `start/PayrollCalculator.java` · **Test:** `mvn test -Dtest=PayrollTaxTest` (albo ⌃R w IntelliJ na klasie `PayrollTaxTest`)

## Sytuacja

`PayrollCalculator` liczy pasek wynagrodzenia: składki emerytalną, rentową i chorobową (z rocznym limitem), składkę zdrowotną, PPK, koszty uzyskania przychodu, ulgę dla młodych i zaliczkę na podatek według dwóch progów. Wszystko dzieje się w jednej metodzie `calculate`:

- metoda ma osiem parametrów, w tym cztery `boolean`. Wywołanie dla stażysty wygląda tak:

  ```java
  return calculate(stipend, BigDecimal.ZERO, BigDecimal.ZERO, age, true, false, false, false);
  ```

  Bez zaglądania do sygnatury nie wiadomo, które `false` oznacza dojazd, a które PPK;
- `baseSalary`, `bonus` i `earnedThisYear` zawsze podróżują razem, podobnie dane osoby (`age`, `student` i trzy flagi);
- w środku jest kilkanaście zmiennych lokalnych, które od siebie zależą. `pension`, `disability` i `sickness` są potrzebne do składki zdrowotnej, do podstawy podatku i do kwoty netto:

  ```java
  BigDecimal taxBase = gross.add(ppkEmployer)
          .subtract(pension).subtract(disability).subtract(sickness)
          .subtract(costs)
          .setScale(0, RoundingMode.HALF_UP);
  ```

- warunek `age < 26` stoi w dwóch miejscach i znaczy dwie różne rzeczy (zwolnienie studenta ze składek i ulga dla młodych).

Dział kadr zapowiada zmianę progu podatkowego i nowe koszty uzyskania przychodu. Dziś każda zmiana oznacza czytanie 80 linii jednej metody.

## Zadanie

Rozbierz `calculate` na kroki, które da się przeczytać i zmienić osobno. Wywołania mają mówić, o co chodzi, bez zaglądania do sygnatury. Pasek (kwoty i uwagi, także ich kolejność) ma pozostać identyczny. Nie zmieniaj `PayrollService`, `PayrollInput` ani `Payslip`: to kontrakt, z którego korzystają testy. Metodę `calculate` możesz dowolnie zmieniać, bo testy jej nie wywołują.

## Kroki

Po każdym kroku uruchom `PayrollTaxTest`. Grupa `Start` ma być zielona.

1. **Introduce Parameter Object (⌃T → Introduce Parameter Object) dla `baseSalary`, `bonus`, `earnedThisYear`:** utwórz rekord `MonthlyPay`. Na razie bez sprawdzania danych. Potem dodaj do niego metody `gross()` (suma pensji i premii z zaokrągleniem) i `earnedIncludingThisMonth()`, a w `calculate` użyj ich zamiast własnych obliczeń. W `internPayslip` zamiast `stipend, BigDecimal.ZERO, BigDecimal.ZERO` napisz fabrykę `MonthlyPay.stipend(stipend)`.
   **Dlaczego:** te trzy wartości pojawiają się razem w obu wywołaniach i razem są używane w regule limitu składek i ulgi dla młodych. Rekord nadaje im nazwę („wynagrodzenie za miesiąc”) i przyciąga zachowanie, które dziś siedzi w `calculate`. Sprawdzanie danych w konstruktorze to osobny krok, bo przesuwa moment błędu (slajd 7.6). W tym ćwiczeniu go nie robimy.

2. **Remove Boolean Method Parameters dla `commuter`, `jointFiling` i `ppk`:**
   - utwórz typy wyliczeniowe `IncomeCosts { STANDARD, COMMUTER }` z kwotą kosztów, `Filing { INDIVIDUAL, JOINT }` z progiem podatkowym i `Ppk { ENROLLED, NOT_ENROLLED }`;
   - dodaj nową metodę `calculate` z tymi typami w miejscu trzech flag i przenieś do niej ciało starej. W ciele zamień `if (commuter)` na `costs == IncomeCosts.COMMUTER`, a liczby `250.00`, `300.00`, `10000`, `20000` na `costs.amount()` i `filing.taxThreshold()`;
   - stara metoda zostaje jedną linią, która zamienia flagi na typy (`commuter ? IncomeCosts.COMMUTER : IncomeCosts.STANDARD`) i woła nową. Oznacz ją `@Deprecated`;
   - przełącz `payslip` i `internPayslip` na nową metodę, a starą usuń (⌘⌦ Safe Delete).

   **Dlaczego:** `true, false, false, false` w `internPayslip` nic nie mówi, a pomylenie kolejności dwóch flag skompiluje się bez ostrzeżenia. `IncomeCosts.STANDARD, Filing.INDIVIDUAL, Ppk.NOT_ENROLLED` czyta się wprost. Kwota kosztów i próg przechodzą do typów, więc znika część `if`. Parametr `student` zostaw jako `boolean`. To zwykła dana z kadr („ma status studenta”), a nie przełącznik algorytmu (slajd 7.11, uwaga). Pole `boolean` w `PayrollInput` też jest daną z systemu kadrowego. Zamianę na typy robimy w jednym miejscu, przy wejściu do obliczeń.

3. **Introduce Parameter Object (⌃T) dla `age`, `student`, `costs`, `filing`, `ppk`:** rekord `Employee`. Dodaj do niego metody `young()` (`age < 26`) i `exemptFromContributions()` (`student && young()`) oraz fabryki `Employee.of(PayrollInput)` i `Employee.intern(age)`.
   **Dlaczego:** teraz `calculate(MonthlyPay pay, Employee employee)` ma dwa parametry o mówiących nazwach. Liczba 26 ma jednego właściciela, a reguła „stażysta to student bez PPK i bez szczególnych ustawień” jest zapisana w `Employee.intern`, a nie w czterech literałach.

4. **Extract Method Object (⌃T → Replace Method With Method Object) dla `calculate`:** nowa klasa `NetSalaryCalculation`. Jeśli IntelliJ utworzy klasę wewnętrzną, przenieś ją na zewnątrz (F6 Move). Konstruktor przyjmuje `MonthlyPay` i `Employee`, metoda `calculate()` nie ma parametrów, a zmienne lokalne `gross`, `pension`, `disability`, `sickness`, `health`, `ppkEmployee`, `ppkEmployer`, `taxAdvance`, `notes` stają się polami. `PayrollCalculator.calculate` tylko tworzy obiekt i woła `calculate()`. Skopiuj ciało **bez upraszczania** i uruchom testy.
   **Dlaczego:** spróbuj przed tym krokiem wyodrębnić (⌥⌘M) blok `else` ze składkami. IntelliJ odmówi, bo blok zmienia cztery zmienne naraz (`pension`, `disability`, `sickness`, `health`), a metoda w Javie zwraca jedną wartość. Gdy zmienne są polami, każdy kawałek da się wyodrębnić bez przekazywania wyników. Obiekt tworzymy przy każdym wywołaniu: trzymany w polu `PayrollCalculator` mieszałby dane dwóch pracowników (slajd 7.2).

5. **Break Method w `NetSalaryCalculation`, od najmniejszych kawałków (⌥⌘M Extract Method, ⌥⌘C Extract Constant):**
   - stałe dla stawek i limitów (`PENSION_RATE`, `ANNUAL_CONTRIBUTION_CAP`, `YOUTH_RELIEF_LIMIT`, `TAX_RELIEF` itd.) i metoda `money(BigDecimal)` dla powtarzanego `setScale(2, RoundingMode.HALF_UP)`;
   - `socialContributions()` dla sumy `pension + disability + sickness`, która dziś powtarza się trzy razy;
   - `cappedContributionBase()`, `calculateContributions()`, `calculatePpk()`;
   - `taxBase()`, `youthReliefApplies()`, `progressiveTax(taxBase)`, `calculateTaxAdvance(taxBase)`, `net()`.

   **Dlaczego:** `calculate()` ma opowiadać o pasku na jednym poziomie szczegółowości: składki, PPK, podstawa, zaliczka, netto (slajd 7.5). Uważaj na kolejność: uwagi trafiają do listy w kolejności wykonania, a `notesKeepTheirOrder` tego pilnuje. Przy limicie składek przepisz warunek dokładnie. Przypadek „limit już przekroczony” (`left <= 0`) i „przekroczony w tym miesiącu” (`left < gross`) dają tę samą uwagę, ale inną podstawę. `taxBase` nie musi być polem. Jeśli jest potrzebna tylko w jednym kroku, przekaż ją parametrem.

6. **Porządki:** usuń pola, które stały się zbędne, oznacz `NetSalaryCalculation` jako `final` i pakietową, a metody pomocnicze jako `private`.
   **Dlaczego:** klasa obliczenia jest szczegółem `PayrollCalculator`. Na zewnątrz widać tylko `PayrollService`, a w środku kolejność kroków.

## Gotowe, gdy

- `PayrollTaxTest` jest zielony (grupy `Start` i `Solution`).
- Żadna metoda w `start` nie ma parametru `boolean` sterującego obliczeniem. Wywołanie dla stażysty da się przeczytać bez zaglądania do sygnatury.
- Metoda licząca pasek przyjmuje dwa parametry (`MonthlyPay`, `Employee`) zamiast ośmiu.
- Metoda `calculate()` obiektu obliczenia mieści się w kilku liniach i wymienia kroki paska.
- Liczby 26, 250000, 85528 i stawki występują tylko w deklaracjach stałych albo w typach wyliczeniowych.

## Rozwiązanie

`solution/PayrollCalculator.java`, `solution/NetSalaryCalculation.java`, `solution/MonthlyPay.java`, `solution/Employee.java` oraz typy `IncomeCosts`, `Filing`, `Ppk`. Zwróć uwagę, że `student` został zwykłym polem `boolean` w `Employee`, a zamiana flag z `PayrollInput` na typy odbywa się w jednym miejscu: `Employee.of`.
