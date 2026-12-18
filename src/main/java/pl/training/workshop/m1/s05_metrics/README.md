# m1/s05 – Punkty lojalnościowe ze slajdu: co mierzy V(G), co złożoność poznawcza, a co historia zmian

**Slajdy:** 1.5 (Metryki i podejście cel, pytanie, metryka · Ograniczenia metryk · Złożoność cyklomatyczna · Interpretacja złożoności cyklomatycznej · Złożoność poznawcza · Pokrycie kodu testami · Duplikacja tekstu a powtórzenie wiedzy · Metryki sprzężenia i spójności · Historia zmian jako źródło metryk)
**Technika:** Replace Nested Conditional with Guard Clauses, Extract Method, Decompose Conditional (Fowler); metryki: V(G), złożoność poznawcza, I = Ce/(Ca+Ce), LCOM, hotspoty, współzmienność
**Kod:** `start/LoyaltyPoints.java`, `metrics/` · kontrakt (nie zmieniaj): `LoyaltyRule`, `Order`, `OrderLine`, konstruktor `LoyaltyPoints()`, pakiet `metrics`
**Test:** `scripts/warsztat.sh test m1/s05` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

- **GQM (Basili):** najpierw cel, potem pytanie, na końcu metryka. Metryka bez pytania to liczba bez znaczenia.
- **Ograniczenia metryk.**
  - Każda metryka mierzy jedną wąską cechę.
  - Prawo Goodharta: metryka, która staje się celem, przestaje dobrze mierzyć. Przykład: 80% pokrycia osiągnięte testami bez asercji.
  - Różne narzędzia liczą tę samą metrykę różnie, więc porównuje się wyniki jednego narzędzia w czasie.
- **V(G) (McCabe):** liczba decyzji + 1, czyli liczba ścieżek bazowych i liczba testów potrzebnych, żeby je przejść. Dobrze wskazuje metody trudne do przetestowania, słabiej te trudne do zrozumienia.
- **Złożoność poznawcza (Campbell):**
  - +1 za każde przerwanie liniowego przebiegu;
  - dodatkowo +głębokość zagnieżdżenia dla `if`, pętli, `switch` i `catch`;
  - sekwencja operatorów logicznych +1.

  `switch` z 10 przypadkami ma 1, a trzy zagnieżdżone `if` mają 6.
- **Pokrycie** mówi, co się wykonało, a nie, co sprawdzono. Jakość testów ocenia się testami mutacyjnymi.
- **Duplikacja:** narzędzia dobrze wykrywają klony typów 1 i 2, typ 3 częściowo, a typ 4 prawie wcale. Kosztowne jest powtórzenie wiedzy, które często jest klonem typu 3 albo 4 i umyka narzędziom (patrz m1/s03).
- **Sprzężenie i spójność.** Ca i Ce oraz niestabilność I = Ce / (Ca + Ce) (Martin). LCOM = P − Q, nie mniej niż 0 (Chidamber, Kemerer).
- **Historia zmian (Tornhill).** Hotspot to plik często zmieniany i złożony. Współzmienność to pliki zmieniane razem, nawet gdy się nie importują.

## Sytuacja

Metoda ze slajdu „Złożoność cyklomatyczna”, w postaci, w jakiej zwykle spotyka się ją w starym kodzie: warunek `isPromoted() && !isFree()` rozpisany na dwa zagnieżdżone `if` w pętli:

```java
for (OrderLine line : order.lines()) {      // +1
    if (line.isPromoted()) {                // +2 (zagnieżdżenie 1)
        if (!line.isFree()) {               // +3 (zagnieżdżenie 2)
            points++;
```

V(G) = 6, tak jak na slajdzie, ale złożoność poznawcza wynosi 8. Dział lojalności chce dodać „podwójne punkty w weekend”. Zanim ktoś dopisze czwarty poziom zagnieżdżenia, warto wiedzieć, ile testów potrzeba i co właściwie utrudnia czytanie.

| Wariant | metoda | V(G) | złożoność poznawcza |
| --- | --- | --- | --- |
| start | `loyaltyPoints` | 6 | 8 (1+1+1+2+3) |
| step1 (klauzula strażnicza) | `loyaltyPoints` | **6** | 6 (1+1+1+2+1) |
| step2 (Extract Method) | `loyaltyPoints` | 4 | 3 |
| | `pointsForLine` | 3 | 2 |
| step3 (Decompose Conditional) | `loyaltyPoints` | 4 | 3 |
| | `pointsForLine` | 2 | 1 |
| | `earnsBonus` | 2 | 1 |

Liczby policzono ręcznie według reguł ze slajdów. Narzędzia mogą podać inne wartości, np. inaczej liczyć `continue` albo `?:`.

## Kroki

0. **Przeczytaj `LoyaltyPointsContractTest.BasisPaths`.** Jest tam sześć testów, po jednym na ścieżkę bazową. `BasisPathCountTest` pilnuje, że testów jest dokładnie V(G).
1. **Klauzula strażnicza (`step1`).** Dwa zagnieżdżone `if` zastąp jednym `if (!line.isPromoted() || line.isFree()) continue;`.
   **Dlaczego:** spłaszczenie obniża złożoność poznawczą z 8 do 6, ale V(G) zostaje 6. Decyzje są te same, więc testów potrzeba tyle samo. To najczytelniejsza ilustracja różnicy między metrykami.
2. **Extract Method (`step2`).** Wyodrębnij `pointsForLine(line)`.
   **Dlaczego:** każda metoda ma teraz złożoność poznawczą najwyżej 3. Suma V(G) metod rośnie do 7, bo każda metoda ma własne „+1”. Liczba zachowań do sprawdzenia przez metodę publiczną się nie zmienia.
3. **Decompose Conditional (`step3`).** Warunek dostaje nazwę `earnsBonus(line)`, a `pointsForLine` to `earnsBonus(line) ? 1 : 0`.
   **Dlaczego:** nazwa z języka biznesu („pozycja zarabia premię”) zastępuje odczytywanie negacji. „Podwójne punkty w weekend” to teraz zmiana w jednym, nazwanym miejscu.

Pakiet `metrics/` to narzędzia do drugiej połowy slajdów. Uruchom `metrics/MetricsTest`:

- **`HotspotRanking.from(log, złożoność)`** na fikcyjnym logu `src/test/resources/m1/git-log-shop.txt`:
  - pierwszy jest `OrderService` (8 zmian × 25);
  - `PriceList` ma najwięcej zmian (12), ale jest prosty;
  - `TaxTables` ma największą złożoność (40), ale nikt go nie zmienia, więc w ogóle nie jest hotspotem.
- **`ChangeCoupling.from(log, 3, 0.5)`** zgłasza parę `CartBanner` i `CheckoutShipping`. Pliki się nie importują, ale zmieniają się zawsze razem, bo obie zawierają kopię progu darmowej dostawy (ćwiczenie m1/ex03).
- **`Cohesion.lcom`** i **`Coupling.instability`**. Moduł bez zależności nie ma niestabilności 0, tylko nieokreśloną (0/0).

## Na co uważać

- **Złe odwrócenie warunku w klauzuli strażniczej.** `!(promoted && !free)` to `!promoted || free`, a nie `!promoted && free`. Łapie to `path4_lineNotPromoted`.
- **Granica „ponad 100”.** Wszystkie ścieżki poza drugą używają kwoty dokładnie 100,00 (`NOT_ABOVE_100`), więc zabijają mutację `>` → `>=`. Gdyby ta stała miała wartość 50,00, pokrycie byłoby takie samo, a mutacja by przeżyła (slajd „Pokrycie kodu testami”). Zmiana samej ścieżki 1 nie wystarczy: mutację nadal zabiją ścieżki 3–6.
- **„V(G) spadło, więc mniej testów”.** Po kroku 2 metoda publiczna ma V(G) = 4, ale całe wyliczenie nadal ma 6 ścieżek bazowych. Kontrakt się nie zmienia.
- **Ranking według jednej metryki.** Same zmiany wskazałyby `PriceList` (`frequentButSimpleIsNotFirst`), a sama złożoność `TaxTables` (`complexButUnchangedIsNotHotspot`).
- **Sprzężenie tylko z importów.** `alwaysChangedTogetherIsReported` pokazuje zależność, której analiza importów nie widzi (także `SourceDependencies` z `support/`).
- **Fałszywa precyzja.** Progi współzmienności (co najmniej 3 wspólne commity, stopień 0,5) to umowa: para `PriceList` i `OrderService` ma 4 wspólne commity, ale stopień 0,4, więc wypada spod progu (`occasionalCoChangeIsNotReported`). Raport podaje dane i założenia, a nie trzy miejsca po przecinku (slajd 1.2, „Dane o kosztach i ryzyku”).

## Testy

- `LoyaltyPointsContractTest`: grupa `BasisPaths` z 6 testami, wspólna dla wszystkich wariantów.
- `BasisPathCountTest`: liczy metody `@Test` w `BasisPaths` przez refleksję i porównuje z `CYCLOMATIC_COMPLEXITY = 6`.
- `metrics/MetricsTest`: zwykła klasa (pakiet `metrics` to kontrakt sceny, nie warianty). Ma 10 testów: niestabilność, LCOM, hotspoty i współzmienność na fikcyjnym logu.

## Efekt

Wiadomo, ile testów potrzeba (6), które zmiany poprawiają czytelność bez zmiany liczby testów i dlaczego. Pakiet `metrics/` pokazuje, że o celu refaktoryzacji decyduje zestawienie metryk z historią zmian, a nie jedna liczba.

## Pytanie kontrolne

Czy pełne pokrycie linii oznacza dobre testy? (część 10, „Pytania kontrolne: części 1-3”, pytanie 3). Jaką wartość musiałaby mieć stała `NOT_ABOVE_100`, żeby pokrycie zostało takie samo, a mutacja `>` → `>=` przeżyła, i dlaczego nie wystarczy zmienić samej ścieżki 1?
