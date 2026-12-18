# m8/ex01a – Nowy sposób liczenia VAT na fakturach, wdrażany bez dnia „wielkiego przełączenia”

**Do sceny:** m8/s01a · **Slajdy:** 8.1 (Gałąź w kodzie · Przebieg i ograniczenia gałęzi w kodzie)
**Technika:** gałąź w kodzie / Branch by Abstraction
**Kod:** `start/InvoiceService.java` · kontrakt (nie zmieniaj): `Invoicing`, `Invoice`, `InvoiceLine`, `InvoiceTotals`, `Money`, konstruktor `InvoiceService(Properties config)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m8.ex01a_tax_engine.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`InvoiceService.totals(invoice)` liczy VAT na `double` i zaokrągla go w każdej linii, tak jak `ShopManager.issueInvoice`. Księgowość chce liczyć VAT od sumy netto w każdej stawce, z jednym zaokrągleniem na stawkę. Faktura z trzema liniami po 0,99 zł ma dziś 0,69 zł VAT, a po zmianie będzie mieć 0,68 zł.

Zmiana musi wejść stopniowo. Pierwszy miesiąc rozliczeniowy ma przejść na nowej regule, ale powrót do starej musi być możliwy bez wdrażania.

## Zadanie

Wprowadź gałąź w kodzie ze slajdu 8.1:

- interfejs `TaxCalculator { Money taxFor(Invoice invoice); }`;
- `LegacyTaxCalculator` ze starym kodem;
- `RulesTaxCalculator` z nową regułą;
- przełącznik `tax.engine` (enum `TaxEngine {LEGACY, RULES}`) w jednym miejscu, domyślnie `LEGACY`.

Nie zmieniaj sposobu liczenia netto ani kontraktu.

## Kroki

1. **Wprowadź `TaxCalculator` i przenieś do `LegacyTaxCalculator` obliczenie VAT z pętli, bez żadnych poprawek** (zostaw `double` i `Math.round` w każdej linii). `InvoiceService` woła interfejs.
   **Dlaczego:** kroki 1–2 slajdu nie zmieniają zachowania. Poprawka „przy okazji” to zmiana reguły podatkowej ukryta w refaktoryzacji.
2. **Zaprojektuj interfejs w typach docelowych:** zwraca `Money`, a nie `double`.
   **Dlaczego:** interfejs w typach starego kodu przenosi jego problemy do nowej implementacji.
3. **Napisz `RulesTaxCalculator` w `BigDecimal`:** suma netto stawki × stawka, `HALF_UP` do 2 miejsc.
   **Dlaczego:** nowa implementacja powstaje obok starej, w głównej gałęzi, i na razie nikt jej nie używa.
4. **Dodaj `TaxEngine` i `switch` czytający `tax.engine`, domyślnie `LEGACY`.** W komentarzu przy enumie wpisz właściciela i warunek usunięcia.
   **Dlaczego:** wdrożenie to jeszcze nie wydanie. Element przejściowy bez właściciela zostaje na zawsze.

## Na co uważać

- **Zaokrąglenie w każdej linii to zachowanie starego kodu.** Jeśli przy przenoszeniu zaokrąglisz sumę, faktura zmieni się bez decyzji księgowości. Łapie to `defaultRoundsTaxPerLine` (0,69, a nie 0,68).
- **Domyślnie `LEGACY`.** Domyślne `RULES` oznacza wydanie razem z wdrożeniem. Ten sam test padnie.
- **Powrót do starej reguły musi działać jawnie:** `explicitLegacyKeepsPerLineRounding`.
- **Interfejs bez `double`:** `SolutionTest.calculatorUsesTargetTypes`.
- **Przełącznik ma właściciela i warunek usunięcia:** `SolutionTest.switchHasOwnerAndRemovalCondition`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone (twoje rozwiązanie w `start` przechodzi `StartTest`). Dodatkowe testy `SolutionTest` możesz uruchomić na swoim kodzie, zmieniając pakiet w hooku.
- `InvoiceService` nie zawiera już pętli liczącej VAT.
- `switch` po `TaxEngine` jest jedynym miejscem wyboru implementacji.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na trzy rzeczy:

- `LegacyTaxCalculator` to dosłowna kopia starej pętli. Brzydka, ale zgodna z zachowaniem.
- Netto nadal liczy `InvoiceService` (poza zakresem zmiany).
- Ostatni krok slajdu, czyli usunięcie `LegacyTaxCalculator` i `TaxEngine` po zamknięciu miesiąca, to osobny commit w przyszłości. Komentarz przy enumie mówi, kiedy go zrobić.
