# Część 8. Strategie i dobre praktyki

Sceny tej części dotyczą zmian większych niż jedna klasa. Takie zmiany trwają tygodniami, trafiają na produkcję po kawałku i dotykają kodu wielu zespołów. O powodzeniu decyduje tu nie tylko poprawne przekształcenie, ale też sposób wdrażania, uzgadniania, dokumentowania i pilnowania zmian. Dlatego testy scen sprawdzają także przełączniki, tabele tras, raporty cienia, zapisy decyzji, stany bazowe bramek i zgodność danych między wersjami.

| Scena | Punkt | Technika | Problem w start | Ćwiczenie |
| --- | --- | --- | --- | --- |
| [s01a_branch_by_abstraction](s01a_branch_by_abstraction/README.md) | 8.1 | gałąź w kodzie: abstrakcja w typach docelowych, stary kod przeniesiony bez zmian, przełącznik domyślnie LEGACY, przełączenie, usunięcie elementów przejściowych | `CheckoutService.quote` liczy koszt dostawy w środku metody na `double`; nie ma gdzie postawić nowego cennika obok starego | [ex01a – VAT od sumy stawki](../../exercises/m8/ex01a_tax_engine/README.md) |
| [s01b_strangler_fig](s01b_strangler_fig/README.md) | 8.1 | figowiec dusiciel: punkt przechwycenia z tabelą tras (właściciel, warunek usunięcia), pionowe wycinki, format odpowiedzi bez zmian | klienci wołają `LegacyShopApi` bezpośrednio; nie da się przekierować jednej operacji | [ex01b – API zwrotów](../../exercises/m8/ex01b_returns_api/README.md) |
| [s01c_parallel_run](s01c_parallel_run/README.md) | 8.1 | Separate Query from Modifier, plan skutków (functional core / imperative shell), weryfikacja w cieniu z raportem | `QuoteService.quote` liczy, zapisuje i wysyła e-mail w jednej metodzie; nowej reguły nie da się uruchomić obok starej | [ex01c – PaymentPlan](../../exercises/m8/ex01c_payment_plan/README.md) |
| [s02_boy_scout](s02_boy_scout/README.md) | 8.2 | zasada harcerza: Rename, Extract Method, usunięcie martwego kodu, pętla na `String.join`, potem funkcja w osobnym commicie | trzeba dopisać „pakowanie na prezent”, a dotykana metoda jest nieczytelna | [ex02 – kod kraju na etykiecie](../../exercises/m8/ex02_shipping_label/README.md) |
| [s03_preparatory](s03_preparatory/README.md) | 8.3 | refaktoryzacja przygotowawcza w trzech commitach o jednej intencji, opis zmiany (5 pytań), lista recenzenta | reguła Black Friday wymaga daty zamówienia, której reguły rabatów nie znają | [ex03 – punkty w miesiącu urodzin](../../exercises/m8/ex03_birthday_points/README.md) |
| [s04_adr_living_docs](s04_adr_living_docs/README.md) | 8.4 | ADR, test architektury z samotestem, interfejs słuchacza należący do cennika, rejestr elementów przejściowych i dokument z niego generowany | `pricing` woła wprost `notification`; nikt nie zapisał decyzji, a dokument elementów przejściowych jest nieaktualny | [ex04 – zamówienia a wnętrze lojalności](../../exercises/m8/ex04_orders_loyalty_adr/README.md) |
| [s05_quality_gate](s05_quality_gate/README.md) | 8.5 | bramka jakości (reguły tekstowe i `javac -Xlint:all`), stan bazowy i zapadka, usuwanie przyczyny ostrzeżeń | `System.out` i TODO w dziedzinie, `switch` z przejściem, surowa lista, przestarzały `Locale` | [ex05 – codemod billing.charge i bramka LocalDate.now()](../../exercises/m8/ex05_codemod_billing/README.md) |
| [s06_expand_contract](s06_expand_contract/README.md) | 8.6 | flaga jako `RolloutPolicy` (wyłącznik, stałe koszyki, sól z nazwą funkcji), rozszerz i zwęź: schemat, zapis podwójny, idempotentne uzupełnianie, przełączenie odczytu | `name` w jednej kolumnie, powitanie zgaduje imię, „flaga” to stała w kodzie, stara wersja aplikacji czyta `name` | [ex06 – cena jako JSON v2](../../exercises/m8/ex06_price_json/README.md) |

Zadania dla uczestników: [08-strategie-i-dobre-praktyki.md](../../../../../resources/zadania/08-strategie-i-dobre-praktyki.md).

## Uwagi dla prowadzącego

- **Świadome zmiany zachowania w krokach.** Obsługują je hooki w klasie kontraktu:
  - s01a `step3`: przełączenie na nowy cennik (`engineFor`);
  - s01b: plan tras (`expectedHandler`);
  - s01c `step3`: raport cienia (`runsShadow`);
  - s06: polityka powitania, zapis podwójny i uzupełnianie.

  Dodatkowe testy mają tylko niektóre podklasy kroków: s01a `Step4Test` (sprzątanie), s02 i s03 `Step3Test` (funkcja), s04 `Step4Test` (dokument generowany), s06 `Step4Test` (przełącznik odczytu). Po `scripts/warsztat.sh next` testy `StartTest` w tych scenach przestają pasować do kodu. Pokazuj wtedy `StepKTest`.
- **Testy pomijane.** Testy elementów, które pojawiają się w późniejszym kroku, są we wcześniejszych wariantach pomijane przez `assumeTrue` z podanym powodem. Dotyczy to punktu przechwycenia (s01b), abstrakcji (s01a), ADR i rejestru (s04), stanu bazowego (s05) i uzupełniania (s06).
- **Pliki poza Javą w wariantach.** ADR (`adr/`), dokument elementów przejściowych (`docs/`) i stan bazowy (`quality-baseline.txt`) leżą w katalogu wariantu, więc `scripts/warsztat.sh` kopiuje je razem z kodem.
- **s05 kompiluje kod w teście.** Bramka uruchamia `javac -Xlint:all` przez `javax.tools`, więc wymaga JDK, a nie samego JRE. Pierwszy przebieg trwa około sekundy.
