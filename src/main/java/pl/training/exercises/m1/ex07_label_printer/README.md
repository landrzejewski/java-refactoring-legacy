# m1/ex07 – Drukarka etykiet przewoźnika: trzy strategie, test luki i decyzja-hipoteza

**Do sceny:** m1/s07 · **Slajdy:** 1.7
**Technika:** test luki przepisania, kryteria wyboru strategii, decyzja jako hipoteza, refaktoryzacja lokalna (Extract Method, nazwane stałe)
**Kod:** `start/LabelPrinter.java`, `start/LabelDecision.java`, dostarczone przepisanie `NaiveLabelPrinter.java` · kontrakt (nie zmieniaj): `LabelPrinting`, `Parcel`, `Strategy`, `StrategyDecision`, `NaiveLabelPrinter`, konstruktor `LabelPrinter()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m1.ex07_label_printer.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`LabelPrinter` z 2016 roku składa treść etykiety dla drukarki termicznej przewoźnika. Kod jest krótki, ale nieczytelny: jedna metoda, sklejanie napisów, a na końcu tajemnicza normalizacja znaków. Stażysta przepisał go od zera według specyfikacji formatu przewoźnika (`NaiveLabelPrinter`) i proponuje podmianę: „nowy jest czytelny i robi to samo”.

Dane do decyzji:

| Kryterium (slajd 1.7) | Stan |
| --- | --- |
| zachowanie | wartościowe (przewoźnik odrzuca złe etykiety), opisane tylko w kodzie |
| zakres | jedna klasa, jeden klient (moduł wysyłki), jasny kontrakt `LabelPrinting` |
| platforma | Java, bez przeszkód |
| wiedza | autor odszedł; reguły zna tylko kod |
| ciągłość działania | etykiety drukowane codziennie, błąd = paczki wracają |
| ekonomia | przewoźnik planuje zmianę formatu w przyszłym roku |

## Zadanie

1. Napisz test luki: porównaj `LabelPrinter` z `NaiveLabelPrinter` na nazwanych wejściach i wypisz jawnie listę zgubionych reguł.
2. Zapisz decyzję w `start/LabelDecision.decide()`:
   - co najmniej trzy rozważone strategie, w tym pozostawienie;
   - wybraną strategię;
   - eksperyment z limitem czasu;
   - warunki przerwania.
3. Jeśli wybierzesz refaktoryzację lokalną, wykonaj ją: każda ukryta reguła dostaje nazwę i metodę.

Nie zmieniaj treści żadnej etykiety ani `NaiveLabelPrinter`.

## Kroki

1. **Przeczytaj `LabelPrinter` i wypisz reguły,** których nie ma w specyfikacji formatu (cztery linie, wielkie litery).
   **Dlaczego:** to krok „odtworzenie wymagań” z pełnego kosztu przepisania. Reguły znane tylko z kodu są pierwszą pozycją, której brakuje w szacunku stażysty.
2. **Dla każdej reguły napisz test, który przechodzi, gdy implementacje się różnią** (`assertNotEquals`), oraz jeden test zgodności na prostym wejściu.
   **Dlaczego:** test zgodności pokazuje, dlaczego przepisanie wygląda na gotowe. Testy luk pokazują, czego mu brakuje. Lista reguł staje się wymaganiem dla każdej nowej implementacji.
3. **Wypełnij tabelę kryteriów** po stronie „za zmianą stopniową” albo „za przepisaniem” i zapisz decyzję.
   **Dlaczego:** kryteria nie mają równej wagi. Tabela porządkuje dyskusję, a decyzję podejmuje się po porównaniu pełnego kosztu.
4. **Refaktoryzacja lokalna:** wyodrębnij metody dla każdej reguły i nazwij stałe (30 znaków, krok 0,5 kg).
   **Dlaczego:** po kroku 2 zachowanie jest opisane testami. Lokalna zmiana jest tania, a etykiety się nie zmieniają.

## Na co uważać

- **Litera „Ł”.** Normalizacja NFD rozkłada „Ó” i „Ź”, ale „Ł” nie ma rozkładu, dlatego stary kod ma osobne `replace("Ł", "L")`. Usunięcie go jako „zbędnego” łapie `noPolishCharacters` („Paweł” → „PAWEL”).
- **Zaokrąglanie wagi w górę.** `HALF_UP` zamiast `CEILING` daje dla 1,2 kg wynik 1,0. Łapie to `weightRoundedUpToHalfKilo`.
- **Kod pocztowy zagraniczny.** Myślnik dostaje tylko kod pięcioznakowy. Kod `D-10115` zostaje bez zmian (`zipNormalized`).
- **Przepisanie z lukami.** Wybór `REWRITE`, gdy test luki pokazuje cztery zgubione reguły, łapie `rewriteWithGapsIsNotChosen`. Przepisanie wraca do gry dopiero wtedy, gdy nowa implementacja przejdzie `LabelPrinterContractTest`.
- **Dwie strategie zamiast trzech.** „Przepisać czy nie” to wybór między skrajnościami. Test `atLeastThreeStrategiesIncludingLeave` wymaga pozostawienia na liście.

## Gotowe, gdy

- `StartTest`: zero testów pominiętych i czerwonych.
- Twój test luki ma po jednym teście na każdą zgubioną regułę i jawną listę reguł.
- Decyzja ma eksperyment z limitem czasu i co najmniej jeden warunek przerwania.

## Rozwiązanie

- `solution/LabelPrinter.java`: refaktoryzacja lokalna z metodami `recipient`, `normalizeZip`, `billedWeight`, `printable`.
- `solution/LabelDecision.java`: wybór `LOCAL_REFACTOR` spośród `LEAVE`, `LOCAL_REFACTOR` i `REWRITE`, jednodniowy eksperyment z porównaniem etykiet z ostatniego tygodnia oraz trzy warunki przerwania.
- `LabelRewriteGapTest`: wzorcowy test luki. Jeden test zgodności, cztery testy luk i test, że lista `LOST_RULES` ma tyle pozycji, ile testów luk.

Uzasadnienie: zakres jest mały, a kontrakt jasny, co przemawia za przepisaniem. Zachowanie jest jednak opisane tylko w kodzie, wiedzy nie ma u nikogo, a błąd zatrzymuje paczki. Po napisaniu testu luki to „za” przepisaniem słabnie, bo nowa implementacja musiałaby i tak przenieść te same cztery reguły. Refaktoryzacja lokalna daje czytelność za ułamek kosztu. Decyzję ocenia się ponownie przy zmianie formatu przez przewoźnika.
