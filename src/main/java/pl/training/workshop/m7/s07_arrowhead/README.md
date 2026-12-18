# m7/s07 – Zwrot pieniędzy w kształcie strzałki: klauzule strażnicze

**Slajdy:** 7.7 (Zagnieżdżone warunki i zasada jednego wyjścia · Spłaszczenie „strzałki” (Remove Arrowhead Antipattern) · Kolejność warunków i kod na końcu metody)
**Technika:** Replace Nested Conditional with Guard Clauses (Fowler), Extract Method, Invert If Condition (IDE)
**Kod:** `start/RefundService.java` · kontrakt (nie zmieniaj): `Order`, `RefundResult`, konstruktor `RefundService(List<RefundResult>)` i metoda `refund(Order, long)`
**Test:** `scripts/warsztat.sh test m7/s07` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Antywzorzec strzałki (Arrowhead) to metoda z warunkami zagnieżdżonymi w sobie, w której właściwa praca leży na najgłębszym poziomie wcięcia. Często wynika z zasady jednego wyjścia z funkcji (single entry, single exit). W językach bez automatycznego zwalniania zasobów ułatwiała ona sprzątanie. W Javie z `finally` i `try-with-resources` to uzasadnienie zniknęło, a koszt czytania został.

Klauzula strażnicza sprawdza przypadek szczególny na początku i od razu kończy metodę. Warunki odwraca się **po jednym, od zewnętrznego**, z testami po każdym kroku. Odwrócenie warunku złożonego wymaga praw De Morgana: zaprzeczeniem `a && b` jest `!a || !b`. Odwrócenie porównania wymaga operatora przeciwnego: zaprzeczeniem `x <= y` jest `x > y`, a nie `x >= y`.

Ograniczenia (slajd „Kolejność warunków i kod na końcu metody”):

- kolejność strażników decyduje, który błąd zobaczy klient przy kilku naruszeniach;
- kod na końcu metody pierwotnej wykonywał się dla każdej ścieżki, więc najpierw trzeba wyodrębnić część decyzyjną;
- przy wielu warunkach, z których każdy daje inny wynik, lepsza bywa tabela reguł albo polimorfizm (część 6).

## Sytuacja

`RefundService.refund(Order, long amountGrosze)` to przykład ze slajdu przeniesiony do działu zwrotów sklepu: cztery poziomy `if`, wynik w zmiennej `result` i na końcu `auditLog.add(result)`. Żeby ustalić, kiedy zamówienie dostaje `NOT_PAID`, trzeba dopasować `else` do właściwego `if` trzy poziomy wyżej. Dział reklamacji chce dodać regułę „zwrot możliwy do 30 dni”. Nie wiadomo, na którym poziomie ją wstawić.

## Kroki

0. **Przeczytaj `RefundContractTest`.** Oprócz pięciu wyników są tam cztery testy na pułapki: kolejność przy dwóch naruszeniach, dwie granice (0 i kwota równa zapłacie) i audyt każdej ścieżki.
1. **Extract Method `attempt` (`step1`).** Całe drzewo warunków trafia do `attempt(order, amount)`, które zwraca wynik. `auditLog.add(result)` zostaje w `refund`.
   **Dlaczego:** bez tego pierwszy wczesny `return` pominąłby zapis audytu. Instrukcje końcowe zostają w metodzie wywołującej (slajd 7.7).
2. **Strażnik `order == null` (`step2`).** Odwracamy najbardziej zewnętrzny warunek. Wnętrze traci jeden poziom wcięcia.
   **Dlaczego:** zaczynamy od zewnątrz, bo tylko wtedy odwrócenie nie zmienia kolejności sprawdzeń.
3. **Strażnicy `!isPaid()` i `amount <= 0` (`step3`).** Kolejność taka sama jak w zagnieżdżeniu.
   **Dlaczego:** zaprzeczeniem `amount > 0` jest `amount <= 0`, więc zero nadal daje `INVALID_AMOUNT`. Zamiana kolejności tych dwóch strażników zmieniłaby wynik dla nieopłaconego zamówienia z ujemną kwotą.
4. **Ostatnie porównanie i bez zmiennej wyniku (`step4`).** `amount <= paid` odwrócone na `amount > paid` przez Invert If Condition. Na końcu metody zostaje ścieżka podstawowa: `order.refund(amount); return OK;`.
   **Dlaczego:** IDE zna operator przeciwny. Ręcznie łatwo napisać `>=`, a test bez przypadku granicznego tego nie zauważy.

## Na co uważać

- **Kolejność strażników.** Dla nieopłaconego zamówienia z ujemną kwotą start zwraca `NOT_PAID`. Strażnik kwoty postawiony przed strażnikiem opłacenia zwróciłby `INVALID_AMOUNT`. Łapie to `unpaidWithNegativeAmountReportsNotPaid`.
- **Wczesny `return` przed `auditLog.add`.** Spłaszczanie bezpośrednio w `refund` bez kroku 1 sprawia, że `NO_ORDER`, `NOT_PAID`, `INVALID_AMOUNT` i `EXCEEDS_PAID` znikają z audytu. Łapie to `everyResultIsAudited`.
- **`>=` zamiast `>`.** Ręczne odwrócenie `amount <= paid` jako `amount >= paid` przenosi zwrot całej zapłaty do `EXCEEDS_PAID`. Łapie to `refundOfWholePaymentIsOk`.
- **`< 0` zamiast `<= 0`.** Zaprzeczeniem `amount > 0` jest `amount <= 0`. Z `< 0` kwota zero przeszłaby dalej i zwróciła `OK` bez zwrotu. Łapie to `zeroAmount`.
- **`finally` zamiast wyodrębnienia.** `try { ... } finally { auditLog.add(...) }` też zapisze każdy wynik, ale zapisze go też po wyjątku, czego start nie robił. Do tego potrzebna jest zmienna wyniku, której chcieliśmy się pozbyć.

## Testy

`RefundContractTest` zawiera 9 testów wspólnych dla start i kroków 1–4. Żaden krok nie zmienia zachowania. Pięć testów opisuje wyniki, a cztery pilnują pułapek ze slajdu. Podklasy przekazują tylko referencję `new ...RefundService(auditLog)::refund`.

## Efekt

Każdy przypadek szczególny to jedna linia na początku `attempt`, w kolejności, w jakiej je sprawdzamy. Reguła „zwrot do 30 dni” to nowy strażnik w jasno określonym miejscu, np. po `NOT_PAID`, a jej pozycja jest decyzją o kolejności komunikatów. Audyt dalej obejmuje każdy wynik, bo zostaje w `refund`.

## Pytanie kontrolne

Dlaczego przed spłaszczaniem warunków wyodrębnia się część decyzyjną do osobnej metody? Co by się stało z dziennikiem audytu, gdyby wczesne `return` pojawiły się bezpośrednio w `refund`?
