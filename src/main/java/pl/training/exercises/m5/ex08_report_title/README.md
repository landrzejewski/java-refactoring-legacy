# m5/ex08 – Raport, którego tytuł liczy konstruktor klasy bazowej

**Do sceny:** m5/s08 · **Slajdy:** 5 (bez numeru) – Wywołania metod nadpisywanych w konstruktorze
**Technika:** wartość zależna od podklasy liczona przy wywołaniu (metoda szablonowa bez wywołania w konstruktorze), potem nowa reguła jako osobna zmiana
**Kod:** `start/Report.java`, `start/MonthlySalesReport.java` · kontrakt (nie zmieniaj): `SalesReport`; konstruktory `DailySalesReport(LocalDate, BigDecimal)`, `MonthlySalesReport(YearMonth, String, BigDecimal)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex08_report_title.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Klasa bazowa `Report` liczy tytuł w konstruktorze:

```java
protected Report(LocalDate from, LocalDate to) {
    this.from = from;
    this.to = to;
    this.title = buildTitle();   // metoda nadpisywana w konstruktorze
}
```

Dziś to działa, ale przypadkiem: oba `buildTitle()` korzystają tylko z pól klasy bazowej (`from()`), które są już przypisane. Dział kontrolingu prosi, żeby tytuł raportu miesięcznego zawierał region: „Sprzedaż miesięczna 2026-11 – Mazowsze”. Region jest polem `MonthlySalesReport`. Dopisanie go do `buildTitle()` da „Sprzedaż miesięczna 2026-11 – null”.

## Zadanie

Najpierw usuń pułapkę (refaktoryzacja, zachowanie bez zmian), potem dodaj region do tytułu (nowa reguła).

## Kroki

1. **Spróbuj naiwnie.** Dopisz `+ " – " + region` do `buildTitle()` w start i uruchom testy. Zobacz „null” w `noTitleContainsNull`. Cofnij zmianę.
   **Dlaczego:** żeby zobaczyć, że pole `final` podklasy jest `null`, dopóki działa konstruktor bazy.
2. **Usuń wywołanie z konstruktora.** `Report` nie przechowuje tytułu. `title()` jest `final` i woła `buildTitle()` przy każdym wywołaniu. `render()` korzysta z `title()`. Testy `StartTest` mają przejść bez zmian.
   **Dlaczego:** konstruktor woła tylko metody prywatne, statyczne lub `final` (slajd). Wartość zależna od podklasy jest liczona przy użyciu, gdy obiekt jest gotowy.
3. **Dodaj region do tytułu.** To już nie refaktoryzacja – osobny commit i osobny test. W `StartTest` nadpisz hook `monthlyTitleShowsRegion()`, żeby zwracał `true` (tak jak robi to `SolutionTest`).

## Na co uważać

- **Nowa reguła przed refaktoryzacją.** Region w tytule przy wywołaniu w konstruktorze daje „null”. Łapią to `noTitleContainsNull` i `monthlyTitle`.
- **Obejście przez przekazanie regionu w górę.** Dodanie parametru `region` do konstruktora `Report` „żeby był przypisany wcześniej” przenosi pole wariantu do klasy bazowej (dzienny raport nie ma regionu) i zostawia pułapkę dla następnej podklasy.
- **Dwie zmiany w jednym kroku.** Jeśli refaktoryzacja i nowy tytuł pójdą razem, a test padnie, nie wiadomo, która zmiana go zepsuła.

## Gotowe, gdy

- `StartTest` (z hookiem `monthlyTitleShowsRegion()` zwracającym `true`) i `SolutionTest` są zielone.
- Konstruktor `Report` nie woła żadnej metody nadpisywalnej, a `title()` i `render()` są `final`.

## Rozwiązanie

`solution/`: `Report` bez pola `title`, `title()` i `render()` są `final`, a `MonthlySalesReport.buildTitle()` zawiera region. `DailySalesReport` się nie zmienił – poprawka bazy nie wymaga zmian w podklasach.
