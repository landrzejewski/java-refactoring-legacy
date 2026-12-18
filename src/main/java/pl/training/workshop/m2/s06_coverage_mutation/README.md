# m2/s06 – Polityka zwrotów: 100% pokrycia linii, zero ochrony, i co z tym zrobić

**Slajdy:** 2.6 (Pokrycie kodu · Wykonanie kodu a sprawdzenie wyniku · Testy mutacyjne · Pokrycie jako miara i jako cel)
**Technika:** pokrycie linii, gałęzi i warunków (JaCoCo); testy mutacyjne (DeMillo, Lipton, Sayward; PIT); Replace Nested Conditional with Guard Clauses, Decompose Conditional, Extract Method (Fowler)
**Kod:** `start/RefundPolicy.java` (dokładnie kod ze slajdu) · kontrakt (nie zmieniaj): `RefundRules`, konstruktor `RefundPolicy()`
**Test:** `scripts/warsztat.sh test m2/s06` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Pokrycie kodu** to miara części kodu wykonanej przez testy:

- pokrycie linii (instrukcji);
- pokrycie gałęzi: każdy `if` osobno prawdą i fałszem;
- pokrycie warunków: każdy składnik `a && b`.

Pokrycie gałęzi jest dokładniejsze od pokrycia linii. **Pokrycie mierzy wykonanie, a nie sprawdzenie.** O tym, co zostało sprawdzone, decydują asercje.

**Testy mutacyjne** wprowadzają do kodu małe zmiany (mutanty): `>` na `>=`, `-` na `+`, usunięte wywołanie. Dla każdego mutanta uruchamiają testy. Jeśli któryś test padnie, mutant jest zabity. Jeśli żaden, mutant przeżył i to miejsce nie jest chronione. Wynik to odsetek zabitych mutantów. Część mutantów jest **równoważna** oryginałowi i żaden test ich nie zabije. W Javie używa się narzędzia PIT, zwykle tylko dla zmienianego fragmentu, bo jest kosztowne.

**Pokrycie jako cel.** Prawo Goodharta mówi, że wskaźnik, który staje się celem, przestaje mierzyć to, czemu służył. Próg 80% najtaniej osiąga się testami bez asercji. Rozsądniej jest:

- sprawdzać próg tylko dla nowego i zmienianego kodu;
- stosować zapadkę: pokrycie może rosnąć, ale nie spadać;
- przed refaktoryzacją przejrzeć niewykonane gałęzie zmienianego fragmentu.

## Sytuacja

```java
BigDecimal refund(int daysSincePurchase, BigDecimal paid) {
    BigDecimal refund = paid;
    if (daysSincePurchase > 14) { refund = paid.multiply(HALF); }
    refund = refund.subtract(FEE).max(BigDecimal.ZERO);
    if (daysSincePurchase > 30) { refund = BigDecimal.ZERO; }
    return refund;
}
@Test void refund() { new RefundPolicy().refund(40, new BigDecimal("100.00")); }  // brak asercji
```

Zespół chce przepisać regułę czytelniej, bo dział prawny zapowiada zmianę okresu zwrotu. Raport pokrycia pokazuje 100% linii, więc „jest przetestowane”. Przed refaktoryzacją trzeba sprawdzić, ile to naprawdę znaczy.

## Kroki

0. **Praca nad testami, zanim ruszysz kod.** Wynik każdego etapu widać w testach sceny:
   - **Test bez asercji.** `CoverageTest.slideTestCoversAllLinesButHalfTheBranches`: wywołanie `refund(40, …)` wykonuje 7 z 7 instrukcji i tylko 2 z 4 gałęzi. `MutantKillTest.noAssertionTestKillsNothing`: zabija 0 z 4 mutantów.
   - **Asercja wyniku.** Test `slideCaseWithAssertion` sprawdza, że wynik to `0`. Pokrycie się nie zmienia. Ochrona rośnie tylko dla błędów, które zmieniają wynik po 30 dniach (np. usunięte `refund = ZERO`). Żadnego z czterech mutantów sceny ten przypadek nie zabija, bo po 30 dniach każdy z nich też zwraca 0. Mutanty operatorów porównania przeżywają, dopóki nie ma przypadków granicznych (`withoutBoundariesComparisonMutantsSurvive`).
   - **Granice i nietypowe przypadki.** Dochodzą przypadki 14/15 dni, 30/31 dni, kwota mniejsza od opłaty, kwota równa opłacie i `null`. Teraz `everyNonEquivalentMutantIsKilled`: wynik mutacyjny 4/4. Mutant równoważny `> 30 → >= 31` przeżywa (`equivalentMutantSurvives`) i tak ma być.

   Dopiero teraz kontrakt (`RefundPolicyContractTest`) jest siatką bezpieczeństwa dla refaktoryzacji.
1. **Guard clause (`step1`).** „Po 30 dniach nic” idzie na początek metody. Przed nim `Objects.requireNonNull(paid)`.
   **Dlaczego:** reguła, która na końcu nadpisywała wynik, czyta się teraz pierwsza. `requireNonNull` zachowuje wyjątek: start dla `null` i 40 dni zgłaszał `NullPointerException` przy mnożeniu, a sam guard zwróciłby 0.
2. **Decompose Conditional i Extract Method (`step2`).** Powstają `isAfterReturnWindow`, `isLateReturn`, `minusFee` oraz stałe `FULL_REFUND_DAYS = 14` i `RETURN_WINDOW_DAYS = 30`.
   **Dlaczego:** zapowiedziana zmiana okresu zwrotu to zmiana jednej stałej, a każdą granicę pilnują przypadki po obu jej stronach.

## Na co uważać

- **Guard clause bez `requireNonNull`.** `refund(40, null)` zwraca 0 zamiast wyjątku. Łapie to `nullPaidThrows`. Moment i typ wyjątku należą do zachowania (punkt 2.1).
- **Skala `BigDecimal`.** Wyniki mają różne skale: `90.00`, `40.000` (z mnożenia przez 0.5), `0` (stała `ZERO`) i `0.00` (`max` zwraca `this`, gdy kwota równa się zero). „Uproszczenie” `minusFee` do `signum() <= 0 ? ZERO : …` zmienia `0.00` na `0`. Łapie to `equalToFeeKeepsScale`. Jeżeli skala nie ma znaczenia dla klientów, to decyzja właściciela reguły i osobna zmiana.
- **Mutant równoważny.** `> 30` i `>= 31` to dla `int` ten sam warunek. Pisanie testu, który ma go „zabić”, to strata czasu. Narzędzie nie odróżni mutanta równoważnego od nierównoważnego: każdego ocalałego mutanta ocenia się ręcznie, a równoważny odnotowuje się i pomija.
- **„Wystarczy 100% linii”.** Do pełnego pokrycia gałęzi wystarczą dwa wywołania bez asercji (`secondCaseCompletesBranchCoverage`). Pokrycie wskazuje kod niewykonany, ale nie mówi, czy wykonany kod jest sprawdzony.
- **Narzędzia w projekcie.** Główny `pom.xml` ma JaCoCo (`mvn verify` → `target/site/jacoco/index.html`). PIT można dodać jako wtyczkę `pitest-maven` z `<targetClasses>` ograniczonym do zmienianego pakietu. W scenie mutanty są ręczne, żeby było widać, co narzędzie robi.

## Testy

| klasa | co pokazuje |
| --- | --- |
| `RefundPolicyContractTest` (7, wspólny dla start, step1, step2) | pełne zachowanie z granicami, skalą i `null`; tabela `CASES` |
| `CoverageTest` (2) | test ze slajdu daje 100% instrukcji i 50% gałęzi; drugi przypadek daje 100% gałęzi bez żadnej asercji |
| `MutantKillTest` (4) | 4/4 mutantów zabitych przez `CASES`, mutant równoważny przeżywa, test bez asercji zabija 0, bez granic mutanty porównań przeżywają |

Mutanty to lambdy w `RefundMutants`, każda z jedną zmianą względem start. `TracedRefundPolicy` to kopia start z licznikami w miejscach, w których JaCoCo wstawia sondy.

## Efekt

Reguła zwrotu czyta się jak regulamin. Okres zwrotu i próg pełnej kwoty to stałe. Każda granica ma przypadki po obu stronach. Zamiast „100% pokrycia” zespół ma mierzalną informację: wszystkie nierównoważne mutanty zmienianego fragmentu są zabite.

## Pytanie kontrolne

Test ma 100% pokrycia linii, a wynik mutacyjny wynosi 0. Co to mówi o teście? Jakie przypadki trzeba dodać, żeby zabić mutanty operatorów porównania?
