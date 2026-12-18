# m7/s02 – Wycena zamówienia: obiekt metody tam, gdzie Extract Method zawodzi

**Slajdy:** 7.2 (Przepływ danych a wyodrębnianie metody · Obiekt metody (Extract Method Object) · Zastosowanie i ograniczenia obiektu metody)
**Technika:** Extract Method Object (Beck, „Smalltalk Best Practice Patterns”: Method Object; Fowler: Replace Function with Command), potem Extract Method
**Kod:** `start/OrderTotalsService.java` · kontrakt (nie zmieniaj): `TotalsCalculator`, `Order`, `Line`, `Totals`, konstruktor `OrderTotalsService()`
**Test:** `scripts/warsztat.sh test m7/s02` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Extract Method (punkt 4.1) wymaga ustalenia przepływu danych. Zmienne, które fragment tylko czyta, stają się parametrami. Zmienna, którą fragment modyfikuje i która jest potem używana, staje się wartością zwracaną. Metoda w Javie zwraca jedną wartość, więc bezpośrednie wyodrębnienie działa tylko wtedy, gdy fragment modyfikuje **najwyżej jedną** taką zmienną.

**Obiekt metody** to klasa utworzona z jednej metody. Parametry i zmienne lokalne stają się jej polami, a ciało trafia do `compute()`. Kolejne fragmenty wyodrębnia się wtedy bez parametrów i bez wartości zwracanej, bo dzielą stan przez pola. Cztery kroki ze slajdu:

1. klasa z polami i konstruktorem przyjmującym parametry;
2. ciało przeniesione do `compute()` **bez zmian**, usunięte tylko deklaracje zmiennych, które stały się polami;
3. pierwotna metoda tworzy obiekt i woła `compute()`, potem testy;
4. wyodrębnianie kolejnych fragmentów jako metod nowej klasy.

Wybór techniki zależy od przepływu danych między etapami:

| Przepływ danych | Technika |
| --- | --- |
| etapy przekazują sobie pojedyncze wartości | Extract Method (4.1, 7.5) |
| każdy etap działa na innej strukturze | Split Phase (7.5) |
| kilka zmiennych modyfikowanych w wielu etapach | obiekt metody |

## Sytuacja

`OrderTotalsService.totals(order)` wycenia zamówienie w jednej metodzie. Pętla po liniach modyfikuje trzy zmienne: `net`, `handlingFee` i `discountedLines`. Dalsze etapy (opłata za małe zamówienie, kupon, VAT) z nich korzystają i dopisują kolejne:

```java
for (Line line : order.lines()) {
    ...
    net = net.add(value);                         // 1
    discountedLines++;                            // 2 (w gałęzi promocji)
    handlingFee = handlingFee.add(...);           // 3 (towar delikatny)
}
if (net... < 50) handlingFee = handlingFee.add(...);
if (order.couponPercent() > 0 && discountedLines == 0) discount = net.add(handlingFee)...;
```

Dział finansów chce dodać drugi rodzaj kuponu (kwotowy). Trzeba zmienić środek metody, w której każda zmienna lokalna żyje od pierwszej do ostatniej linii. Extract Method na pętli zwróciłby trzy wartości, czyli potrzebny byłby obiekt wyniku i metoda z wieloma parametrami, mniej czytelna niż oryginał.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m7/s02 1 2` itd.

0. **Najpierw kontrakt.** `OrderTotalsContractTest` przypina wyniki co do grosza i skali `BigDecimal`. Przeczytaj zwłaszcza `couponIsComputedFromAmountWithFees` i dwa testy na stan obiektu (`repeatedCallsGiveTheSameResult`, `parallelCallsMatchSequential`).
1. **Klasa z polami (`step1`).** Powstaje pakietowa `TotalsCalculation` z polem `order` (parametr) i polami `net`, `handlingFee`, `discount`, `tax`, `gross`, `discountedLines` (dawne zmienne lokalne) oraz konstruktorem `TotalsCalculation(Order)`. Usługa się nie zmienia.
   **Dlaczego:** sama klasa niczego nie zmienia w zachowaniu. Kolejny krok ma gotowe miejsce na ciało metody.
2. **Ciało do `compute()` bez zmian (`step2`).** `compute()` zawiera dosłowną kopię ciała `totals`, bez deklaracji zmiennych, które są już polami. Ten sam typ liczb, ta sama pętla, te same komentarze. Usługa jeszcze liczy sama, więc testy nie widzą różnicy. Porównaj: `diff` fragmentu `start` i `step2/TotalsCalculation.compute()` różni się tylko deklaracjami.
   **Dlaczego:** przeniesienie i poprawki to dwie zmiany. Gdyby oba kroki zrobić naraz i test padł, nie wiadomo byłoby, która zmiana to spowodowała.
3. **Delegowanie (`step3`).** `totals(order)` to teraz `return new TotalsCalculation(order).compute();`, a kopia ciała w usłudze znika. Uruchom testy.
   **Dlaczego:** od tej chwili jedynym kodem wyceny jest obiekt metody. Nowy obiekt na każde wywołanie, bo obiekt przechowuje stan jednego obliczenia.
4. **Wyodrębnianie etapów (`step4`).** Extract Method w `TotalsCalculation`: `sumLines()`, `addHandlingFee()`, `applyPercentDiscount()`, `addTax()`. Metody nie mają parametrów ani wartości zwracanej. `compute()` czyta się jak spis treści.
   **Dlaczego:** to był cel całej operacji. Każdy etap ma nazwę i miejsce, a kupon kwotowy to nowa metoda obok `applyPercentDiscount()`.

## Na co uważać

- **Obiekt metody w polu usługi.** Ruch: „żeby nie tworzyć obiektu przy każdym wywołaniu” trzymać jedną `TotalsCalculation` w polu i przestawiać jej `order`. Pola `net` i `handlingFee` zachowują wtedy wartości z poprzedniego zamówienia. Łapie to `repeatedCallsGiveTheSameResult`, a przy użyciu współbieżnym także `parallelCallsMatchSequential` (wyniki różnych wątków się mieszają).
- **Kolejność wywołań w `compute()`.** Kupon liczy się od kwoty, do której doliczono już opłatę za małe zamówienie. Ruch: „logiczne” przestawienie `applyPercentDiscount()` przed `addHandlingFee()`. Kupon spada wtedy z 3,45 zł na 2,45 zł. Łapie to `couponIsComputedFromAmountWithFees`.
- **Poprawki przy przenoszeniu.** Ruch: w kroku 2 zamienić pętlę na strumień albo `BigDecimal` na `double` „przy okazji”. Strumień sumujący najpierw wartości, a potem liczący promocję, zaokrągli inaczej. Łapie to `multiBuyIsRoundedPerLine`. Nawet gdy wynik przypadkiem się zgodzi, nieudany test nie powie, która z dwóch zmian zawiniła.
- **Skala `BigDecimal` jest obserwowalna.** `0` i `0.00` są różne dla `equals` i `toString`. Pilnuje tego `emptyOrder`.
- **Nie każda długa metoda potrzebuje obiektu metody.** Gdy etapy przekazują sobie pojedyncze wartości, wystarczy Extract Method (7.5). Obiekt metody ma sens, gdy kilka zmiennych przechodzi przez wiele etapów.

## Testy

- `OrderTotalsContractTest` (abstrakcyjny) przypina pełne `Totals` (z liczbą linii w promocji) dla typowego zamówienia, małego zamówienia z kuponem, zaokrągleń promocji, granicy 4/5 sztuk i pustego zamówienia.
- Dwa testy sprawdzają, że obiekt metody nie przecieka stanu: dwa wywołania na tej samej usłudze oraz 1000 zamówień równolegle porównanych z wynikiem sekwencyjnym.
- `StartTest` … `Step4Test` tylko tworzą usługę. Wszystkie warianty przechodzą ten sam zestaw.

## Efekt

`compute()` mówi w czterech linijkach, jak powstaje cena, a kolejność etapów jest jawna. Kupon kwotowy to nowa metoda obok `applyPercentDiscount()` z dostępem do `net` i `handlingFee` bez przekazywania parametrów. Publiczne API usługi się nie zmieniło.

## Pytanie kontrolne

Dlaczego obiekt metody tworzy się przy każdym wywołaniu, a nie raz w konstruktorze usługi? Kiedy zamiast obiektu metody lepiej użyć Split Phase?
