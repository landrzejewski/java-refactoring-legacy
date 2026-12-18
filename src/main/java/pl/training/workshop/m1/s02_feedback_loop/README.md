# m1/s02 – Rabat ilościowy zakopany w przetwarzaniu zamówienia: od „edytuj i módl się” do „zabezpiecz i modyfikuj”

**Slajdy:** 1.2 (Składniki kosztu zmiany · Pętla informacji zwrotnej · Rozkład kosztów w systemie · Rodzaje ryzyka w systemie legacy · Dane o kosztach i ryzyku)
**Technika:** Extract Method (Fowler), przeniesienie do statycznej czystej funkcji, cover and modify (Feathers)
**Kod:** `start/OrderProcessor.java` · kontrakt (nie zmieniaj): `OrderProcessing`, `QuantityPricing`, konstruktor `OrderProcessor()`
**Test:** `scripts/warsztat.sh test m1/s02` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

- **Koszt zmiany** ma pięć etapów: zrozumienie, znalezienie miejsc, wprowadzenie, sprawdzenie, uzgodnienie i wdrożenie. W kodzie legacy rosną etapy 1, 2 i 4, a samo pisanie jest najtańsze.
- **Pętla informacji zwrotnej** to czas od zmiany do odpowiedzi, czy zmiana działa. Testy jednostkowe odpowiadają w sekundach, testy ręczne w godzinach lub dniach, użytkownicy po tygodniach.
- **Dwa style pracy (Feathers):**
  - „edytuj i módl się” (edit and pray): zmieniasz i liczysz, że nic się nie zepsuło;
  - „zabezpiecz i modyfikuj” (cover and modify): najpierw testy, potem zmiana.

  Skrócenie pętli jest zwykle pierwszym krokiem pracy z kodem legacy.
- **Punkty zapalne (hotspots):** zmiany koncentrują się w małej części kodu. Reguła cenowa zmieniana co kwartał może kosztować więcej niż zagmatwany moduł, którego nikt nie dotyka.
- **Pięć rodzajów ryzyka:** funkcjonalne, operacyjne, bezpieczeństwa, wiedzy, ekonomiczne. Przykład ze slajdu, „rabat od 11 sztuk, choć regulamin mówi o 10”, to ryzyko funkcjonalne: reguła znana tylko z kodu.

## Sytuacja

`OrderProcessor.process()` otwiera bazę produkcyjną, liczy sumę z rabatem ilościowym, zapisuje ją i wysyła mail:

```java
ProductionDb db = ProductionDb.connect();          // poza produkcją: wyjątek
...
if (qty > 10) {                                    // komentarz mówi: regulamin od 10 sztuk
    lineTotal = lineTotal.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);
}
```

Dział cennika zmienia rabaty kilka razy w roku. Jedyny sposób sprawdzenia zmiany to wdrożenie na serwer i uruchomienie `main` z numerem zamówienia. Pętla informacji zwrotnej trwa dzień, a rozbieżności „od 10 czy od 11 sztuk” nikt nie zauważył, bo nikt nie potrafił tego tanio sprawdzić.

## Kroki

0. **Uruchom `StartTest` i spójrz na raport.** Test `processNeedsProductionDatabase` przechodzi, czyli `process()` nie ruszy w teście. Cztery testy reguły rabatu są pominięte (skipped). Tak wygląda pętla informacji zwrotnej w liczbach: dla reguły cenowej wynosi ona „nigdy”.
1. **Extract Method (`step1`).** Wyodrębnij liczenie wartości jednej linii (ciało pętli) do prywatnej metody `discountedLineTotal(qty, unitPrice)`.
   **Dlaczego:** to najmniejszy bezpieczny krok bez testów. Wykonuje go automat IDE, a reguła dostaje nazwę i granice. Testy reguły wciąż są pominięte: prywatna metoda instancyjna nadal siedzi w klasie, której nie da się utworzyć z bazą.
2. **Statyczna czysta funkcja (`step2`).** Przenieś metodę do `BulkDiscount.lineTotal(qty, unitPrice)` (public static). `process()` deleguje do niej.
   **Dlaczego:** funkcja nie czyta bazy, nie wysyła maili i nie zależy od zegara. `Step2Test` podaje ją do kontraktu, a cztery pominięte testy nagle działają w milisekundach. To moment przejścia od „edytuj i módl się” do „zabezpiecz i modyfikuj”.
3. **Pierwsza zmiana pod osłoną (`step3`).** Nazwij stałe `BULK_THRESHOLD = 10` i `BULK_RATE`, a w Javadoc opisz rozbieżność z regulaminem.
   **Dlaczego:** ta zmiana była wcześniej ryzykowna, bo nie dało się jej sprawdzić. Teraz test natychmiast pokaże, czy nazwanie stałej nie zmieniło granicy.

## Na co uważać

- **„Poprawka” progu przy nazywaniu stałej.** Kto nazwie stałą zgodnie z regulaminem, ma odruch zmienić `>` na `>=`. To zmiana zachowania (rabat od 10 sztuk), a nie refaktoryzacja. Łapie ją test `discountStartsAt11_regulationSays10`. Ryzyko funkcjonalne usuwa się decyzją właściciela cennika i osobnym commitem.
- **Rabat od ceny jednostkowej.** `unitPrice * 0.95` zaokrąglone i pomnożone przez 11 daje 104,39 zamiast 104,40. Łapie to test `roundsLineNotUnitPrice`.
- **„Wartość minus zaokrąglony rabat”.** 12,10 − 0,61 = 11,49, a kod daje 11,50 (zaokrągla wartość po rabacie). Łapie to test `roundsDiscountedTotalNotDiscount`. To częsty „równoważny” zapis, który nie jest równoważny.
- **Usuwanie bazy z `process()` w tej scenie.** To praca na szwach i zależnościach (część 3). Tu skracamy pętlę tylko dla reguły, która zmienia się najczęściej. `processNeedsProductionDatabase` przechodzi w każdym kroku.
- **Ryzyko operacyjne i bezpieczeństwa** nie znika dzięki testom reguły. Wymagają automatyzacji wdrożeń i monitoringu (slajd 1.2, „Rodzaje ryzyka”).

## Testy

- `FeedbackLoopContractTest`: `processNeedsProductionDatabase` (każdy wariant) i grupa „reguła rabatu ilościowego” z czterema testami.
- Hook `pricing()` zwraca `null` w `StartTest` i `Step1Test`, więc grupa jest tam pominięta przez `assumeTrue`. `Step2Test` i `Step3Test` podają `BulkDiscount::lineTotal`.
- Te same cztery testy przechodzą w step2 i step3, czyli przeniesienie i nazwanie stałych nie zmieniły zachowania.

## Efekt

Reguła, która zmienia się najczęściej, ma pętlę informacji zwrotnej liczoną w milisekundach. Rozbieżność z regulaminem jest nazwana i utrwalona. Decyzję o niej może podjąć właściciel cennika, a jej skutek będzie widoczny w jednym teście.

## Pytanie kontrolne

Który etap kosztu zmiany (ze slajdu „Składniki kosztu zmiany”) skrócił krok 2, a którego nie ruszył?
