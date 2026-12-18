# Moduł 4, scena s08. Move Field - próg VIP należy do sali

**Technika:** Self-Encapsulate Field, Move Field, Move Method (reguła idzie za danymi) · **Slajd:** 4.5
**Kod:** `start/Screening.java`, `start/Hall.java`, `start/SeatPricer.java` · **Test:** `scripts/warsztat.sh test m4/s08` (albo ⌃R w IntelliJ na `S08EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s08”

## Teoria

Pole powinno należeć do klasy, która reprezentuje pojęcie opisywane przez jego wartość. Pole w złej klasie przyciąga tam metody, które z niego korzystają, a dane, które powinny być wspólne, są powielane w wielu obiektach i mogą się rozjechać.

Mechanika Move Field (Fowler): najpierw ukryj pole za akcesorem, żeby wszystkie odczyty przechodziły przez jedno miejsce (Self-Encapsulate Field). Potem dodaj pole w klasie docelowej i przestaw akcesor źródła na nowe pole. Na końcu usuń stare pole i przełącz klientów. Ważne jest, żeby nie było okresu z dwiema zapisywalnymi kopiami: zapis, który trafi tylko do jednej, wprowadza rozbieżność trudną do wykrycia.

Przeniesienie danych to połowa pracy. Reguła, która na tych danych działa, też powinna pójść za nimi, inaczej nowy właściciel jest tylko workiem z getterem. I uwaga: przeniesienie pola do obiektu współdzielonego zmienia znaczenie danych. Jeśli różne seanse jednej sali naprawdę miały różne progi, przeniesienie usuwa informację i nie jest już refaktoryzacją.

## Sytuacja

To, od którego rzędu miejsca są VIP, jest cechą sali, a pole siedzi w seansie. Do tego jest pakietowe, więc `SeatPricer` czyta je wprost i powtarza regułę, którą zna już `Screening.isVip`:

```java
public final class Screening {
    private final Hall hall;
    private final int format;
    final int vipFromRow;            // każdy seans ma własną kopię
    ...
}
// SeatPricer
BigDecimal price = row >= screening.vipFromRow ? base.add(VIP_SURCHARGE) : base;
```

Dwa seanse w tej samej sali mogą się więc nie zgadzać co do tego, czy fotel w rzędzie 9 jest VIP.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s08 0 1` (0 = start).

1. **Self-Encapsulate Field (`step1`).** Pole `vipFromRow` staje się prywatne, powstaje akcesor `vipFromRow()`, a `isVip` i `SeatPricer` czytają próg tylko przez niego.
   **Dlaczego:** teraz jest jedno miejsce, które mówi, skąd bierze się próg. W następnym kroku zmieniamy tylko to miejsce.
2. **Move Field do `Hall` (`step2`).** `Hall` dostaje pole i parametr konstruktora, `Screening` traci pole i parametr, a jego akcesor zwraca `hall.vipFromRow()`.
   **Dlaczego:** w jednym ruchu, bez okresu z dwiema kopiami. Wycena się nie zmienia, ale zmieniają się konstruktory, więc poprawiamy każde miejsce, które tworzy sale i seanse (tu adaptery w teście).
3. **Reguła idzie za danymi, akcesor przejściowy znika (`step3`).** `Hall` dostaje `isVip(row)`, `Screening.isVip` pyta salę, `SeatPricer` pyta seans raz (zmienna `vip`) zamiast porównywać surowy próg, a nieużywane akcesory `vipFromRow()` znikają (Safe Delete).
   **Dlaczego:** dopiero teraz próg ma jednego właściciela i jedną regułę. To cztery małe ruchy w jednym snapshocie, więc na żywo test uruchamiamy po każdym z nich.

## Na co uważać

- Pole czytane przez refleksję, ORM (kolumna w tabeli seansów), serializację albo `equals` i `hashCode`. Find Usages tego nie pokaże.
- Modyfikatory, które nie przechodzą same: `final`, `volatile`, `transient`.
- Migracja zapisów przed odczytami albo dwie zapisywalne kopie „na chwilę”.
- Dane, które naprawdę się różniły (np. seans z inną konfiguracją foteli). Wtedy Move Field jest zmianą zachowania i najpierw trzeba sprawdzić dane.

## Testy

- `S08EquivalenceTest` - ta sama wycena po każdym kroku: rząd na progu, rząd poniżej progu i mała sala z innym progiem. Adaptery `start` i `step1` podają próg do `Screening`, a `step2` i `step3` do `Hall`.
- `S08SingleSourceOfTruthTest` - po co ta scena: w `start` dwa seanse w tej samej sali mogą różnie odpowiedzieć na „czy rząd 9 jest VIP” (`startLetsScreeningsInOneHallDisagree`), a w `step3` sala decyduje za wszystkie seanse.

## Efekt

W `step3` próg VIP ma jednego właściciela (`Hall`) i jedną regułę (`Hall.isVip`), a `SeatPricer` nie zna już progu. Kosztem jest zmieniony konstruktor `Screening`, a w systemie z bazą danych także migracja kolumny do tabeli sal.
