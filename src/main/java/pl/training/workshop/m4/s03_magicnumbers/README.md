# Moduł 4, scena s03. Stałe z nazwą zamiast magicznych liczb

**Technika:** Extract Constant, Replace Magic Literal (Replace Magic Numbers with Named Constants) · **Slajdy:** 4.2, 4.10
**Kod:** `start/OrderPricer.java` · **Test:** `scripts/warsztat.sh test m4/s03` (albo ⌃R w IntelliJ na `S03EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s03”

## Teoria

Magiczna liczba to literał, którego znaczenie nie wynika z zapisu. `10` w warunku może oznaczać rząd VIP, próg zniżki grupowej albo kwotę za punkt lojalnościowy. Problemem nie jest sama liczba, tylko ukryta decyzja: przy zmianie reguły trzeba przejrzeć wszystkie wystąpienia i przy każdym zgadywać, czy dotyczy tej samej decyzji.

Replace Magic Literal to powód zmiany, a Extract Constant (⌥⌘C) to jej mechanika: literał zastępuje pole `static final` z nazwą roli. Dwie zasady: osobna stała dla każdej decyzji, nawet gdy wartości są równe, i nazwa opisująca rolę (`GROUP_MIN_TICKETS`), a nie wartość (`TEN`).

Granice: nie każdy literał jest magiczny (`0` na początku sumy, `100` przy procentach, skala zaokrąglenia), a wartość zmieniana bez wdrożenia (cennik, limit od działu sprzedaży) należy do konfiguracji albo bazy, a nie do stałej w kodzie.

## Sytuacja

`OrderPricer.summary` liczy cenę biletów, opłatę online i punkty lojalnościowe. W metodzie są: 25.00, 32.00, 40.00, 0.25, 0.30, 0.40, 5.00, 12, 10, 10.00, 10, 0.90, 2.00, 0.00 i `BigDecimal.TEN`.

```java
if (t.row() >= 10) {                                   // od którego rzędu jest VIP?
    p = p.add(new BigDecimal("10.00"));
}
...
if (o.tickets().size() >= 10) {                        // od ilu biletów jest grupa?
    tickets = tickets.multiply(new BigDecimal("0.90"));
}
int points = tickets.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
```

Cztery „dziesiątki” to cztery różne decyzje. Jedna wspólna stała związałaby je ze sobą: podniesienie progu grupy przesunęłoby rząd VIP.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s03 0 1` (0 = start).

1. **Extract Constant dla kwot z cennika (`step1`).** `BASE_PRICE_2D`, `BASE_PRICE_3D`, `BASE_PRICE_IMAX`, `MORNING_REDUCTION`, `VIP_SURCHARGE`, `ONLINE_FEE_PER_TICKET`, `NO_FEE`.
   **Dlaczego:** kwoty to najłatwiejszy przypadek: każda ma jedno znaczenie. `BigDecimal` jest niezmienny, więc `private static final` naprawdę jest stałą.
2. **Replace Magic Literal dla progów reguł (`step2`).** `MORNING_ENDS_AT_HOUR`, `VIP_FROM_ROW`, `GROUP_MIN_TICKETS`, `GROUP_PRICE_FACTOR`, `AMOUNT_PER_LOYALTY_POINT`. Gdy IntelliJ zapyta o zastąpienie wszystkich wystąpień 10, odmawiamy.
   **Dlaczego:** trzy liczby 10 dostają trzy stałe, bo zmieniają się z różnych powodów. Wynik się nie zmienia, ale od teraz każdą regułę można zmienić osobno.
3. **Extract Constant dla stawek zniżek (`step3`).** `STUDENT_DISCOUNT`, `SENIOR_DISCOUNT`, `CHILD_DISCOUNT`.
   **Dlaczego:** domyka cennik. Obliczenie „cena razy (1 minus zniżka)” zostaje takie samo.

## Na co uważać

- `final` blokuje tylko przypisanie. `static final List` z `new ArrayList<>()` każdy może zmienić. Stałe kolekcje twórz przez `List.of`.
- Publiczne `static final int` i `String` to stałe czasu kompilacji: kompilator wkleja wartość do klas klienta. Po zmianie wartości klient bez rekompilacji widzi starą liczbę. `BigDecimal` nie jest wklejany. Dlatego stałe w tej scenie są prywatne.
- Postać stałej musi odpowiadać postaci literału: `new BigDecimal("0.1")` to dokładnie 0.1, a `new BigDecimal(0.1)` to binarne przybliżenie.
- Liczby 2 i 3 w wyborze formatu to kody typu, a nie pozycje cennika. Nie zamieniaj ich na `FORMAT_3D = 2`, tylko zostaw na Replace Type Code with Class (moduł 6).

## Testy

- `S03EquivalenceTest.everyStepSummarizesOrdersTheSameWay` - cztery zamówienia dla start i trzech kroków: kasa i online, rano i 12:00, rząd 10 i niższy, 9 i 10 biletów (próg grupy), wszystkie typy zniżek.
- `S03EquivalenceTest.finalDoesNotMakeACollectionConstant` - pokazuje, że `final` na liście nie chroni zawartości, a `List.of` tak.

## Efekt

W `step3` każda kwota, stawka i próg ma prywatną stałą z nazwą roli, a trzy progi o wartości 10 mają trzy różne nazwy. Piętnaście stałych w jednej klasie to sygnał, że cennik jest osobną odpowiedzialnością: następnym ruchem (już poza tą sceną) byłoby przeniesienie go do własnej klasy albo do konfiguracji.
