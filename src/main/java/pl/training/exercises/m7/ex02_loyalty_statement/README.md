# m7/ex02 – Zestawienie punktów lojalnościowych: pięć liczników w jednej pętli

**Do sceny:** m7/s02 · **Slajdy:** 7.2
**Technika:** Extract Method Object (Replace Function with Command), potem Extract Method
**Kod:** `start/LoyaltyStatement.java` · kontrakt (nie zmieniaj): `StatementGenerator`, `PointsEntry`, `EntryType`, `Statement`, konstruktor `LoyaltyStatement()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex02_loyalty_statement.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Klub lojalnościowy co miesiąc wysyła klientom zestawienie punktów. Zawiera ono punkty naliczone i wykorzystane w miesiącu, saldo, punkty wygasające w następnym miesiącu oraz poziom klubu (BRONZE, SILVER, GOLD) z liczbą punktów brakujących do następnego.

`LoyaltyStatement.forMonth` liczy to w jednej pętli, która modyfikuje pięć zmiennych: `earned`, `redeemed`, `balance`, `expiring` i `yearEarned`. Dalsza część metody korzysta z nich wszystkich. Marketing chce dodać poziom PLATINUM i „punkty bonusowe za urodziny”. Każda z tych zmian dotyka środka pętli, a Extract Method nie pomoże, bo fragment zwróciłby kilka wartości.

## Zadanie

Wprowadź obiekt metody i wyodrębnij etapy tak, żeby `forMonth` delegował do nowego obiektu, a ten miał krótką metodę `compute()`.

Nie zmieniaj:

- wyników,
- jednej pętli po historii (podział na kilka pętli albo strumieni to osobna zmiana),
- konstruktora.

## Kroki

Po każdym kroku uruchom testy.

1. **Klasa z polami.** Utwórz pakietową `StatementCalculation`. Pola to parametry (`history`, pochodne `month`: `first`, `last`, `yearStart`, `next`) i zmienne lokalne (`earned`, `redeemed`, `balance`, `expiring`, `yearEarned`, `tier`, `toNext`).
   **Dlaczego:** pola zastąpią parametry i wartości zwracane, których nie da się przekazać przez Extract Method.
2. **Ciało do `compute()` bez zmian.** Skopiuj ciało `forMonth` i usuń tylko deklaracje, które stały się polami.
   **Dlaczego:** dosłowna kopia to zmiana, którą łatwo sprawdzić. Poprawki przy przenoszeniu ukryłyby przyczynę ewentualnego błędu.
3. **Delegowanie.** `forMonth` zwraca `new StatementCalculation(history, month).compute()`.
   **Dlaczego:** od tej chwili jest jedno miejsce obliczeń. Nowy obiekt na każde wywołanie.
4. **Etapy.** Wyodrębnij `scanHistory()` (z `addEarned`/`addRedeemed`), `capExpiringAtBalance()` i `assignTier()`.
   **Dlaczego:** PLATINUM to zmiana w `assignTier()`, a punkty urodzinowe to nowa metoda obok `addEarned`. Żadna z tych zmian nie wymaga czytania całości.

## Na co uważać

- **Kolejność etapów.** Limit „nie wygaśnie więcej niż saldo” liczy się po całej historii, czyli po odjęciu wszystkich wykorzystań. Ruch: wywołać `capExpiringAtBalance()` przed `scanHistory()` albo przenieść limit do środka pętli. Łapie to `expiringIsCappedAtBalanceAfterRedemptions`.
- **Obiekt w polu generatora.** Ruch: jedna `StatementCalculation` na cały `LoyaltyStatement`. Drugie zestawienie zaczyna wtedy od sum pierwszego. Łapią to `repeatedCallsAreIndependent` i `parallelCallsMatchSequential`.
- **Granice dat.** Pierwszy i ostatni dzień miesiąca należą do miesiąca, a okno poziomu obejmuje 12 pełnych miesięcy. Przepisując `!isBefore` na `isAfter`, przesuniesz granicę. Łapią to `monthlyStatement` i `tierFromTwelveMonths`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `forMonth` ma jedną linię, a `compute()` składa się z wywołań etapów i utworzenia `Statement`.
- Żadna metoda `StatementCalculation` nie ma parametrów poza pojedynczym wpisem historii.

## Rozwiązanie

Rozwiązanie jest w plikach `solution/LoyaltyStatement.java` i `solution/StatementCalculation.java`. Zwróć uwagę, że pętla została jedna, a jej ciało rozdziela tylko wpisy na `addEarned` i `addRedeemed`. Komentarz w `compute()` mówi, dlaczego limit wygasania jest po skanowaniu historii.
