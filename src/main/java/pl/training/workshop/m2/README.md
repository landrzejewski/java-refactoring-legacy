# Część 2. Fundamenty refaktoryzacji

Sceny tej części budują dwie rzeczy, bez których refaktoryzacja nie jest bezpieczna. Pierwsza to jasne kryterium, co wolno zmienić: zachowanie obserwowalne i dwa kapelusze. Druga to testy, które to kryterium sprawdzają. Każda scena pokazuje oba poziomy jednocześnie: kod zmienia się małymi krokami, a testy pokazują, kiedy przechodzący zestaw coś chroni, a kiedy tylko sprawia takie wrażenie. Przykłady to fałszywe alarmy testów sprzężonych z implementacją, mutanty, które przeżywają przy 100% pokrycia, i fake bez testu kontraktowego.

Wspólne zasady scen:

- **Błąd znaleziony w trakcie refaktoryzacji utrwala się testem, a nie naprawia** (`knownBug_weightTruncated`, `bulkDiscountFrom11_regulationSays10`).
- **Testy sprzężone z implementacją działają tylko na `start`.** Kolejne kroki pokazują ich fałszywy alarm testem `assertThrows` (`ImplementationCoupledTest`, `OvermockedCheckoutTest`). Po `scripts/warsztat.sh jump` ten test zrobi się czerwony. To zamierzony pokaz.
- **Testy, których wariant nie umożliwia (brak szwu), są pomijane przez `assumeTrue`**, a nie czerwone.

| Scena | Punkt prezentacji | Technika | Problem w start | Ćwiczenie |
| --- | --- | --- | --- | --- |
| [s01_observable_behavior](s01_observable_behavior/README.md) | 2.1 | Rename, Extract Method, Extract Class pod osłoną testów każdego rodzaju zachowania obserwowalnego | `PaymentService.pay` z jednoliterowymi nazwami; nagłówek CSV z nazw pól przez refleksję, kolejność obciążenie → mail → opłacone, kwota według domyślnego `Locale` | [ex01_refund_effects](../../exercises/m2/ex01_refund_effects/README.md) |
| [s02_two_hats](s02_two_hats/README.md) | 2.2 | dwa kapelusze: refaktoryzacja przygotowawcza (Extract Method, stałe) → czerwony test → funkcja → porządki; błąd utrwalony, nie naprawiony | `ShippingCostCalculator` ze `switch` na napisach; klasa linku śledzenia rozwiązywana z `carriers.properties`; trzeba dodać `PARCEL_LOCKER` | [ex02_loyalty_weekend](../../exercises/m2/ex02_loyalty_weekend/README.md) |
| [s03_test_points](s03_test_points/README.md) | 2.3 | algorytm zmiany Feathersa, test przez miejsce testowania, Extract Class, Extract Variable, Inline Method; czułość testu (`>` → `>=`) | reguła ceny w prywatnym `calculateTotal`; jedyny test woła ją refleksją i liczy wywołania `VatRates` | [ex03_invoice_due_date](../../exercises/m2/ex03_invoice_due_date/README.md) |
| [s04_test_pyramid](s04_test_pyramid/README.md) | 2.4 | test systemowy → Extract Method → Extract Class + testy jednostkowe → repozytorium + test integracyjny → Parameterize Constructor i jeden test okablowania | `ShopApp.handle` liczy cenę, pisze `orders.csv` i `mail.log` w jednej metodzie | [ex04_stock_reservation](../../exercises/m2/ex04_stock_reservation/README.md) |
| [s05_test_doubles](s05_test_doubles/README.md) | 2.5 | dummy/stub/fake/spy/mock w rolach ze slajdu, test kontraktowy fake'a, Extract Class `OrderPricing` | `CheckoutService` ze slajdu z przemockowanym testem (strict mocks, kolejność, brak asercji wyniku) | [ex05_loyalty_enrollment](../../exercises/m2/ex05_loyalty_enrollment/README.md) |
| [s06_coverage_mutation](s06_coverage_mutation/README.md) | 2.6 | pokrycie linii i gałęzi, ręczne mutanty i mutant równoważny; Guard Clause, Decompose Conditional | `RefundPolicy.refund` ze slajdu i test bez asercji `refund(40, 100.00)`: 100% linii, 0 zabitych mutantów | [ex06_shipping_fee_mutants](../../exercises/m2/ex06_shipping_fee_mutants/README.md) |
| [s07_characterization](s07_characterization/README.md) | 2.7 | testy charakteryzujące (zła asercja), golden master z maską, szwy `Clock`/`Locale`, test równoważności (literały + ziarno) | `LegacyPricing` z rabatem od 11 sztuk; `DailyOrdersReport` z `now()`, domyślnym `Locale` i `HashMap` | [ex07_manifest_golden_master](../../exercises/m2/ex07_manifest_golden_master/README.md) |
| [s08_seams](s08_seams/README.md) | 2.8 | Extract and Override Call → Parameterize Constructor + Extract Interface → Introduce Instance Delegator | `DailySalesReport.send()` ze slajdu: `new SalesDatabase()`, `LocalDate.now()`, statyczne `SmtpMailer.send` | [ex08_stock_reorder](../../exercises/m2/ex08_stock_reorder/README.md) |

Zadania dla uczestników: [`src/main/resources/zadania/02-fundamenty-refaktoryzacji.md`](../../../../../resources/zadania/02-fundamenty-refaktoryzacji.md).
