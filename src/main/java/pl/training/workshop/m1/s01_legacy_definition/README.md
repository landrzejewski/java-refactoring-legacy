# m1/s01 – Sumy zamówienia bez testów: kiedy kod przestaje być legacy i jak opisać, co w nim nie gra

**Slajdy:** 1.1 (Pochodzenie terminu i definicja Feathersa · Kod legacy jako wysoki koszt zmiany · Obszary, w których ujawnia się kod legacy · Defekt, zapach kodu, dług techniczny, ryzyko)
**Technika:** test charakteryzujący (Feathers), utrwalenie defektu testem, rzetelny opis problemu: fakt, kontekst, konsekwencja, dowód
**Kod:** `start/OrderTotals.java`, `start/OrderConfirmationMail.java` · kontrakt (nie zmieniaj): `TotalsCalculation`, `ConfirmationText`, `CartLine`, `Totals`, konstruktory bezargumentowe obu klas
**Test:** `scripts/warsztat.sh test m1/s01` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

- **Definicja Feathersa:** kod legacy to kod bez testów. Bez testów nie wiadomo, czy zmiana czegoś nie zepsuła, więc zmienia się kod rzadko i ostrożnie. O tym, czy kod jest legacy, nie decyduje wiek.
- **Definicja operacyjna:** kod legacy to kod, którego zmiana wymaga nieproporcjonalnie dużo pracy albo niepewności w stosunku do wielkości zmiany. To relacja między kodem a zmianami, które trzeba w nim wprowadzić.
- **Sześć obszarów:** zachowanie, struktura, technologia, dane, eksploatacja, wiedza. Pojedynczy objaw rzadko przesądza o stanie systemu.
- **Pięć rodzajów ustaleń:** defekt, zapach, dług, ryzyko, ograniczenie. Każdy wymaga innego postępowania, dlatego ocena „ten kod jest zły” nie pozwala podjąć decyzji.
- **Rzetelny opis problemu** ma cztery części: fakt, kontekst, konsekwencję i dowód.

## Sytuacja

`OrderTotals` liczy sumy zamówienia: towary, rabat stałego klienta, dostawę i VAT. Klasa działa na produkcji od lat i nie ma ani jednego testu. W Javadoc stoi reguła z regulaminu (§4): „VAT 23% naliczamy od wartości towarów po rabatach oraz od kosztu dostawy”. Kod robi coś innego:

```java
BigDecimal afterDiscount = goods.subtract(discount);
BigDecimal shipping = afterDiscount.compareTo(new BigDecimal("200")) < 0 ? new BigDecimal("14.99") : ...;
BigDecimal vat = afterDiscount.multiply(new BigDecimal("0.23")).setScale(2, RoundingMode.HALF_UP);
```

Marketing potrzebował kwoty rabatu w mailu, więc `OrderConfirmationMail` liczy ją drugi raz, z innym zapisem progu (`paidOrders > 9` zamiast `>= 10`).

Zmiana progu rabatu wymaga dziś: znalezienia wszystkich kopii (bez testów nie wiadomo, ile ich jest), zgodnej poprawki i ręcznego sprawdzenia maila oraz sum. To wysoki koszt zmiany w sensie operacyjnym, choć kod ma tylko 40 linii.

## Kroki

0. **Przeczytaj `OrderTotalsContractTest`.** Testy charakteryzujące przechodzą już na `start`, bo opisują to, co kod robi. Gdyby test nie przechodził na start, opisywałby wymaganie, a nie zachowanie.
1. **Testy charakteryzujące (`step1`).** Grupa „krok 1” utrwala sumy, granicę darmowej dostawy (200,00 zł włącznie), próg liczony po rabacie i zgodność obu kopii reguły lojalnościowej. W kodzie zmienia się tylko Javadoc, który wskazuje testy.
   **Dlaczego:** w sensie Feathersa kod właśnie przestał być legacy. Od teraz każda zmiana ma odpowiedź w sekundach, a nie po reklamacji klienta.
2. **Defekt utrwalony, nie naprawiony (`step2`).** Test `defect_shippingNotTaxed` zapisuje obecny wynik (VAT 41,17 zł) i obok wynik według regulaminu (44,61 zł). W kodzie pojawia się komentarz z nazwą testu.
   **Dlaczego:** naprawa zmienia kwoty na rachunkach, więc to zmiana zachowania. Decyduje o niej właściciel reguły, a wykonuje się ją jako osobny test i osobny commit. W tej scenie defekt nazywamy i dokumentujemy, ale go nie naprawiamy.
3. **Opis problemu jako dane (`step3`).** Rekord `Finding(kind, fact, context, consequence, evidence)` odrzuca opis bez którejkolwiek części. `FindingKind` ma pięć rodzajów z kolumną „Postępowanie” ze slajdu. `OrderTotalsFindings` zawiera cztery ustalenia o kodzie start: defekt, zapach, ograniczenie i ryzyko.
   **Dlaczego:** opis z dowodem da się porównać z innymi i przedyskutować. Opinia „ten kod jest zły” nie mówi, czy to błąd, koszt czy zagrożenie, więc nie wskazuje postępowania.

## Na co uważać

- **Naprawa defektu „przy okazji”.** Jeśli w kroku 2 dopiszesz dostawę do podstawy VAT, padnie `defect_shippingNotTaxed` i `smallOrderPaysShipping`. To dobrze: zmiana zachowania musi być widoczna i świadoma.
- **Duplikacja to jeszcze nie defekt.** Kopie reguły lojalnościowej są dziś zgodne. Sklasyfikowanie ich jako `DEFECT` łapie test `duplicatedLoyaltyRuleIsSmellNotDefect`. To zapach, czyli hipoteza do sprawdzenia w kontekście planowanych zmian (slajd 1.4).
- **Zmiana jednej kopii.** Zmiana progu tylko w `OrderTotals` (np. `>= 11`) wywraca `loyaltyCopiesAgreeAtBoundary`.
- **Opis bez dowodu.** `new Finding(..., " ")` rzuca wyjątek (`findingWithoutEvidenceIsRejected`). Dowodem może być test, zgłoszenie albo dane z historii repozytorium.
- **Granica darmowej dostawy.** `< 200` vs `<= 200`: koszyk za dokładnie 200,00 zł ma darmową dostawę (`freeShippingFrom200Inclusive`).
- **Defekt czy ograniczenie?** Stawka 23% to ograniczenie (ustawa), ale pominięcie dostawy w podstawie to defekt, bo narusza i regulamin, i tę samą ustawę.

## Testy

- `OrderTotalsContractTest` (abstrakcyjny): grupa „krok 1” (6 testów charakteryzujących) i „krok 2” (utrwalony defekt). Przechodzi na każdym wariancie, bo żaden krok nie zmienia zachowania.
- `Step3Test` ma dodatkowo grupę „krok 3”: walidację `Finding` i klasyfikację ustaleń. Typy `Finding` i `FindingKind` istnieją dopiero w `step3`.

## Efekt

Każda zmiana sum ma szybką odpowiedź z testów. Wiadomo, które zachowanie jest błędem (z wartością według regulaminu), które jest zapachem do oceny, a które wynika z ustawy. Decyzja o naprawie VAT może zapaść osobno, na podstawie opisu z dowodem.

## Pytanie kontrolne

Dlaczego wiek kodu nie decyduje o tym, czy jest to kod legacy? (część 10, „Pytania kontrolne: części 1-3”, pytanie 1)
