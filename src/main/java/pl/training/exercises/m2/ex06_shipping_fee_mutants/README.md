# m2/ex06 – Opłata za dostawę: pełne pokrycie, a trzy mutanty żyją

**Do sceny:** m2/s06 · **Slajdy:** 2.6
**Technika:** pokrycie linii i gałęzi a testy mutacyjne (PIT); analiza wartości granicznych; Decompose Conditional (Fowler)
**Kod:** `start/ShippingFeePolicy.java` · kontrakt (nie zmieniaj): `ShippingFees`, konstruktor `ShippingFeePolicy()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m2.ex06_shipping_fee_mutants.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`ShippingFeePolicy.fee(orderValue, weightKg)` liczy opłatę za dostawę:

- od 200.00 zł włącznie dostawa jest darmowa;
- do 5 kg włącznie kosztuje 14.99;
- do 20 kg włącznie 24.99;
- powyżej 20 kg 49.99.

Cztery przypadki z `ShippingFeeCases.STARTER` dają **100% pokrycia linii i gałęzi**, a pipeline CI przepuszcza zmiany po osiągnięciu progu 80%.

Zespół chce uporządkować kod przed zapowiedzianą zmianą progów wagowych. Wcześniej trzeba ustalić, czy te cztery testy w ogóle by ją zabezpieczyły.

## Zadanie

1. Zabij pięć mutantów z `ShippingFeeMutants.TO_KILL`.
2. Wskaż, dlaczego mutant `EQUIVALENT` jest równoważny.
3. Pod osłoną nowych przypadków przeprowadź Decompose Conditional.

## Kroki

1. **Przeczytaj `MutantKillTest.starterCasesLeaveMutantsAlive`.** Dla każdego ocalałego mutanta zapisz, jaka wartość wejściowa by go zabiła, zanim spojrzysz na `ShippingFeeCases.FULL`.
   **Dlaczego:** mutant, który przeżył, wskazuje konkretne miejsce, gdzie podobny błąd przeszedłby niezauważony (slajd „Testy mutacyjne”).
2. **Dopisz przypadki po obu stronach każdej granicy:** 199.99/200.00 zł, 5/5.1 kg, 20/20.5 kg. Dodaj też przypadek „ciężka, ale darmowa”.
   **Dlaczego:** mutanty operatorów porównania zabija tylko para wartości tuż przy granicy (slajd 2.7, „Dobór przypadków testowych”).
3. **Mutant równoważny.** Wyjaśnij, dlaczego `compareTo(...) > -1` nie da się odróżnić od `>= 0`. Nie pisz testu, który ma go zabić.
   **Dlaczego:** `compareTo` zwraca `int`, a dla liczb całkowitych `x > -1` i `x >= 0` to ten sam warunek. Oba są więc prawdziwe dla tych samych danych. Narzędzie pokaże taki mutant jako ocalały, a to, że jest równoważny, ocenia się ręcznie.
4. **Decompose Conditional.** Powstają `qualifiesForFreeShipping`, `byWeight` i stałe progów. Uruchom `StartTest`, potem tak samo ułożone testy na swojej wersji.

## Na co uważać

- **„100% pokrycia, więc jest przetestowane”.** Przypadki startowe wykonują każdą linię i każdą gałąź, a mimo to M1, M2 i M3 przeżywają. Pokrycie mówi, co zostało wykonane, a nie co sprawdzone.
- **Próg darmowej dostawy jest włącznie** (`>=`). Przy Decompose Conditional łatwo zapisać `isAboveFreeThreshold` z `>`. Łapie to przypadek „200.00: już darmowa”.
- **Progi wagowe na `double`.** `5.1` i `20.5` to wartości, które mają sens w domenie (waga z dokładnością do 0.1 kg), i leżą wyraźnie po drugiej stronie progów. `5.1` nie jest dokładnie reprezentowalne jako `double`, ale nie ma to tu znaczenia. Nie wymyślaj granic typu `5.000000001`.
- **Pisanie testu pod mutanta równoważnego** kończy się testem, który niczego nie sprawdza, albo zmianą kodu na siłę.
- **Mutanta M5** (usunięty warunek darmowej dostawy) zabija już jeden przypadek startowy. Usunięte wywołanie albo instrukcja to najłatwiejszy do wykrycia rodzaj mutanta.

## Gotowe, gdy

- `MutantKillTest.fullCasesKillAll` jest zielony dla Twoich przypadków: 5 z 5 mutantów zabitych.
- Potrafisz w jednym zdaniu uzasadnić, dlaczego mutant równoważny przeżywa.
- `StartTest` i `SolutionTest` są zielone, a w `fee` nie ma liczb wpisanych wprost.

## Rozwiązanie

Rozwiązanie składa się z `ShippingFeeCases.FULL` (7 przypadków) i `solution/ShippingFeePolicy.java`. Zwróć uwagę na dwie rzeczy:

- Każdy przypadek pełnego zestawu ma w nazwie granicę, którą chroni.
- Przypadek „ciężka, ale darmowa” sprawdza kolejność warunków: darmowa dostawa wygrywa z wagą. Bez niego przeniesienie sprawdzenia ciężkiej paczki przed warunek darmowej dostawy przeszłoby niezauważone (lekkie darmowe paczki z pozostałych przypadków dalej dają 0.00).

Zastanów się, czy ten przypadek zabija któregoś z mutantów, czy chroni coś, czego mutanty nie dotykają.
