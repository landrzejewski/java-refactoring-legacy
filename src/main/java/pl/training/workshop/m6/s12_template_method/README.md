# m6/s12 – Dwa raporty sprzedaży z tym samym algorytmem: utworzenie metody szablonowej

**Slajdy:** 6.12 (Ten sam algorytm w kilku podklasach · Wzorzec Metoda szablonowa · Utworzenie metody szablonowej (Form Template Method) · Metoda szablonowa a Strategia) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Form Template Method (Fowler, wyd. 1; Kerievsky), Extract Method, Pull Up Method
**Kod:** `start/CsvSalesReport.java`, `start/HtmlSalesReport.java` · kontrakt (nie zmieniaj): `SalesReportRenderer`, `Sale`, konstruktory bezargumentowe obu raportów
**Test:** `scripts/warsztat.sh test m6/s12` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Metoda szablonowa (Template Method) to wzorzec operacyjny. Klasa bazowa definiuje szkielet algorytmu, czyli kolejność kroków, a podklasy dostarczają wybrane kroki:

- **operacje pierwotne** (primitive operations) to kroki obowiązkowe, metody abstrakcyjne;
- **punkty zaczepienia** (hooks) to kroki z domyślną implementacją, które podklasa może nadpisać.

Metoda główna jest `final`, więc kolejności kroków nie da się zmienić w podklasie. Sterowanie jest odwrócone: klasa bazowa woła metody podklas (zasada Hollywood, „nie dzwoń do nas, my zadzwonimy do ciebie”).

Form Template Method ma cztery ruchy: wyodrębnij różniące się fragmenty pod tymi samymi nazwami, fragmenty identyczne przenieś w górę, różniące się zadeklaruj w bazie jako abstrakcyjne, a na końcu przenieś metodę główną do bazy jako `final`. Najtrudniejszy jest pierwszy ruch, bo **kopie rzadko są identyczne**. Każdą różnicę trzeba ocenić: przypadkowa znika, celowa staje się krokiem albo hakiem, a niejasną rozstrzyga właściciel reguły.

Metoda szablonowa wybiera wariant przez dziedziczenie, raz, przy tworzeniu obiektu. Gdy warianty różnią się w kilku niezależnych wymiarach (format × okres rozliczeniowy), podklas przybywa multiplikatywnie i lepsza jest Strategia (6.1).

## Sytuacja

`CsvSalesReport` i `HtmlSalesReport` dziedziczą po pustym `SalesReport` i każda ma własną, pełną kopię algorytmu: sortowanie po dacie, nagłówek, wiersze, suma.

```java
for (Sale sale : sorted) {
    if (sale.amount().signum() == 0) {
        continue; // wiersze zerowe pomijane - nikt nie pamięta, kto i dlaczego o to prosił
    }
    out.append(sale.date()).append(';')...;
    total = total.add(sale.amount());
}
```

Księgowość chce, żeby raport pomijał zwroty przy sumowaniu. Dziś to zmiana w dwóch miejscach, a kopie już się rozjechały: różnią się trzema szczegółami.

| różnica | gdzie | status | co z nią robimy |
| --- | --- | --- | --- |
| sortowanie strumieniem vs kopia + `sort` | obie | przypadkowa: oba stabilne, oba nie zmieniają wejścia | znika w kroku 2 |
| suma zaokrąglana HALF_UP do groszy | HTML | celowa (wymóg działu sprzedaży) | hak `roundTotal` |
| wiersze z kwotą zero pomijane | CSV | **niejasna – do decyzji właściciela reguły** | hak `includes`, zachowanie bez zmian |

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s12 0 1` (0 = start).

0. **Najpierw testy różnic.** `SalesReportContractTest` zapisuje dokładny tekst obu raportów, a osobnymi testami trzy różnice z tabeli wyżej i pustą listę (CSV `total;0`, HTML `0.00`). Przeczytaj je przed pierwszym ruchem.
1. **Extract Method w obu podklasach (`step1`).** Powstają `header()`, `row(Sale)`, `footer(BigDecimal)` o identycznych nazwach i sygnaturach. Zmienne lokalne dostają te same nazwy (`out`, `sale`, `total`).
   **Dlaczego:** krok 4 wymaga, żeby treść `render` była w obu klasach identyczna. Bez wspólnych nazw nie da się tego sprawdzić wzrokiem ani `diff`.
2. **Pull Up `sortedByDate` i `totalOf` (`step2`).** Identyczne kroki trafiają do `SalesReport`. Przypadkowa różnica w sposobie sortowania znika.
   **Dlaczego:** w górę idzie tylko to, co w obu kopiach znaczy to samo. CSV podaje do `totalOf` te same wiersze, które wypisuje (bez zer). Sumowanie wszystkich wierszy wygląda niewinnie, bo zero nie zmienia wartości sumy, ale zmienia jej skalę: `12.5 + 0.00` to `12.50`.
3. **Deklaracje abstrakcyjne i haki (`step3`).** `SalesReport` deklaruje trzy operacje pierwotne oraz haki `includes(Sale)` (domyślnie `true`) i `roundTotal(BigDecimal)` (domyślnie bez zmian). CSV nadpisuje `includes`, HTML nadpisuje `roundTotal`. Obie metody `render` mają teraz identyczną treść.
   **Dlaczego:** różnice nie znikają, tylko dostają nazwę i jedno miejsce. Niejasna różnica (pomijanie zer) zostaje zachowana do decyzji właściciela.
4. **`final render()` w klasie bazowej (`step4`).** Metoda główna przechodzi do `SalesReport` jako `final`, kopie znikają z podklas.
   **Dlaczego:** kolejność kroków jest teraz jedna. „Pomiń zwroty przy sumowaniu” to zmiana `totalOf` w jednym miejscu.

## Na co uważać

- **Niejasna różnica nie jest przypadkowa.** Naiwny ruch: wspólna pętla bez warunku na zera (CSV zaczyna pokazywać zera) albo warunek w bazie „dla obu” (HTML przestaje je pokazywać). Łapią to `Csv.zeroRowIsSkipped` i `Html.zeroRowIsShown`. Usunięcie haka to decyzja właściciela reguły, osobny commit i osobny test.
- **Zero nie zmienia sumy, ale zmienia jej skalę.** Wspólne `totalOf` wołane na wszystkich posortowanych wierszach, także pominiętych w CSV, daje dla `12.5` i `0.00` wynik `total;12.50` zamiast `total;12.5`, bo `BigDecimal.add` bierze większą skalę składników. Łapie to `Csv.skippedZeroRowDoesNotChangeTotalScale`. Hak `includes` decyduje więc i o wierszach, i o sumie.
- **Celowa różnica ma swój tryb.** Przeniesienie zaokrąglenia do `totalOf` psuje CSV (`Csv.totalIsNotRounded`), zmiana na `HALF_EVEN` daje 15.00 zamiast 15.01 (`Html.totalIsRoundedHalfUp`).
- **Pusta lista też jest różnicą.** CSV pisze `total;0`, HTML `0.00`. „Ujednolicenie” skali w bazie zmienia CSV (`Csv.emptyList`).
- **Wspólne sortowanie musi być stabilne i nie może zmieniać wejścia.** Dodanie drugiego klucza (numer zamówienia) łapie `sameDateKeepsInputOrder`, a `sales.sort(...)` w miejscu – `acceptsImmutableList` i `callersListIsNotReordered`.
- **Nie wołaj haków z konstruktora klasy bazowej.** Wykonałyby się, zanim podklasa zainicjuje swoje pola.
- **Wiele osi zmienności to sygnał dla Strategii.** Gdy dojdzie raport tygodniowy i miesięczny w obu formatach, podklas będzie cztery, a przy trzech formatach i trzech okresach dziewięć.

## Testy

- `SalesReportContractTest` (abstrakcyjny) ma trzy grupy `@Nested`: raport CSV, raport HTML i wspólne sortowanie. Każdy test różnicy ma w Javadoc naiwny ruch, który łapie.
- `StartTest` … `Step4Test` podają tylko konstruktory obu raportów danego kroku. Ta sama lista testów przechodzi dla każdego wariantu.
- `Step4Test` ma dodatkowy test struktury: `render` jest `final` w `SalesReport`, a podklasy go nie deklarują. Wcześniejsze kroki tego nie spełniają z definicji.

## Efekt

Podklasa raportu to trzy krótkie metody formatu i ewentualnie hak. Nowy format (np. Markdown) to jedna klasa bez kopiowania algorytmu. Zmiana kroku wspólnego, np. pominięcie zwrotów przy sumowaniu, to jedna zmiana w `SalesReport`. Pozostaje decyzja właściciela co do zer w CSV.

## Pytanie kontrolne

Raport ma teraz powstawać w dwóch formatach i dla dwóch okresów rozliczeniowych (dzień, miesiąc). Ile podklas wymaga Metoda szablonowa, a ile klas dałyby dwie Strategie? Kiedy dziedziczenie przestaje się opłacać?
