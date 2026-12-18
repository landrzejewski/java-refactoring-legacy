# m7/s13 – Wyszukiwanie SKU ze zmienną wyniku i flagą: natychmiastowy zwrot

**Slajdy:** 7.13 (Zmienna wyniku i flagi sterujące pętlą · Natychmiastowy zwrot wyniku (Return ASAP) · Ograniczenia natychmiastowego zwrotu)
**Technika:** natychmiastowy zwrot (Return ASAP), poprzedzony wyodrębnieniem metody (Extract Method); rozszerzenie klauzul strażniczych z 7.7 (Fowler: Replace Nested Conditional with Guard Clauses)
**Kod:** `start/CatalogSearch.java` · kontrakt (nie zmieniaj): `SkuSearch`, `CatalogItem`, konstruktor `CatalogSearch(List<CatalogItem>, List<String>)`
**Test:** `scripts/warsztat.sh test m7/s13` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Metoda pisana według zasady jednego wyjścia trzyma wynik w zmiennej, którą ustawia w kilku miejscach i zwraca na końcu. Pętla wyszukująca dostaje do tego flagę (`found`), która ją zatrzymuje. Czytelnik nie wie, czy wynik jest już ostateczny, dopóki nie dojdzie do ostatniej linii. Warunek pętli łączy dwie niezależne informacje: czy zostały elementy i czy wynik już znaleziono.

Natychmiastowy zwrot kończy metodę instrukcją `return` w miejscu, w którym wynik jest ostateczny. Znikają zmienna wyniku i flaga. To te same klauzule strażnicze co w 7.7, tylko zastosowane do ścieżki sukcesu i do pętli. Trzy kroki ze slajdu:

1. przypisanie i ustawienie flagi → `return`;
2. usunięcie flagi z warunku, `while` z ręcznym indeksem → `for`;
3. usunięcie zmiennej wyniku, końcowy `return` zwraca „brak wyniku”.

Ograniczenia (slajd „Ograniczenia natychmiastowego zwrotu”): instrukcje wykonywane dla każdego wyniku nie mogą zostać pominięte. Licznik zwiększa się przed `return`. Pracę po pętli (dziennik, zwolnienie blokady) przenosi się do metody wywołującej albo do `finally`, ale `finally` działa też po wyjątku, czego pierwotny kod nie robił. Strumień z `findFirst` to osobna zmiana. Długą metodę najpierw się dzieli (7.5).

## Sytuacja

```java
String result = null;
boolean found = false;
int i = 0;
while (!found && i < items.size()) {
    checked++;
    if (items.get(i).matches(query)) { result = items.get(i).sku(); found = true; }
    i++;
}
searchLog.add(query);
return Optional.ofNullable(result);
```

Katalog zawiera pozycje robocze bez SKU (`sku == null`). Jeśli pierwsze dopasowanie to taka pozycja, start kończy szukanie i zwraca pusty wynik. Takie zachowanie łatwo zgubić, bo w kodzie nie widać go wprost. Dział katalogu korzysta z licznika `checked`, a zespół analityki z dziennika zapytań.

## Kroki

0. **Przeczytaj `CatalogSearchContractTest`.** Zobacz zwłaszcza trzy testy: trafienie bez SKU (wynik pusty, `checked == 4`), trafienie na indeksie 2 (`checked == 3`) i wyjątek bez wpisu w dzienniku. To one pilnują ścieżek, które naiwny zwrot psuje.
1. **Wyodrębnienie wyszukiwania (`step1`).** Pętla trafia do prywatnej `search(query)`, a `searchLog.add(query)` zostaje w `firstSkuMatching`.
   **Dlaczego:** `return` w metodzie z dziennikiem pominąłby zapis. Po wyodrębnieniu wczesny zwrot kończy tylko `search`, a dziennik wykonuje się dla każdego wyniku, jak w start. Nie ma tu `finally`, więc wyjątek nadal nie zapisuje dziennika.
2. **`return` w trafieniu (`step2`).** `result = ...; found = true;` zastępuje `return Optional.ofNullable(items.get(i).sku());`. `checked++` stoi przed warunkiem, więc trafienie jest policzone.
   **Dlaczego:** od tej linii wynik jest ostateczny i czytelnik to widzi. `Optional.ofNullable`, a nie `Optional.of`, bo SKU bywa `null`.
3. **Usunięcie flagi, `while` → `for` (`step3`).** Flaga nigdy już nie jest ustawiana, więc warunek `!found` jest zbędny. Pętla z ręcznym indeksem staje się `for`.
   **Dlaczego:** warunek pętli mówi teraz jedno: czy zostały pozycje.
4. **Usunięcie zmiennej wyniku (`step4`).** Końcowy `return` to `Optional.empty()`.
   **Dlaczego:** zmienna `result` zawsze ma wartość `null`, więc jest martwa. Po jej usunięciu każdy `return` jest wynikiem ostatecznym.

## Na co uważać

- **Licznik przed `return`.** Ruch: `return` przed `checked++` (albo `checked++` przeniesione na koniec pętli). Trafienie nie jest liczone. Łapią to `matchAtIndexTwoCountsThree` (2 zamiast 3), `matchWithoutSkuStopsWithEmptyResult` i `counterAccumulates`.
- **Flaga to nie to samo co `result == null`.** Ruch: „uproszczenie” warunku do `while (result == null && ...)` (albo `if (result != null) return`). Po trafieniu bez SKU pętla szuka dalej i zwraca `CASE-2`. Łapie to `matchWithoutSkuStopsWithEmptyResult`.
- **Dziennik po pętli.** Ruch: wczesny `return` w metodzie, która ma `searchLog.add` na końcu. Łapie to `everyPathIsLogged`.
- **`finally` to zmiana zachowania.** Ruch: `try { return search(query); } finally { searchLog.add(query); }`. Przy wyjątku (zapytanie `null`) dziennik dostaje wpis, którego start nie robił. Łapie to `failedSearchIsNotLogged`. Jeśli zespół chce logować nieudane wyszukiwania, to już nie refaktoryzacja – osobny commit i osobny test.
- **Strumień to osobna zmiana.** Ruch: `items.stream().filter(...).map(CatalogItem::sku).findFirst()`. Licznik zostaje 0, a `findFirst` rzuca NPE dla `null` z `map`. Łapią to testy licznika i `matchWithoutSkuStopsWithEmptyResult`.

## Testy

- `CatalogSearchContractTest` (abstrakcyjny) ma trzy grupy `@Nested`: wynik, licznik i dziennik. Każdy wariant przechodzi te same 10 testów. Hooków zmiany zachowania nie ma, bo żaden krok nie zmienia kontraktu.
- `StartTest`, `Step1Test` … `Step4Test` podają tylko konstruktor wariantu.

## Efekt

`search` czyta się od góry do dołu: każdy `return` oznacza wynik ostateczny, a pętla ma jeden warunek. Nowa reguła, na przykład „pomijaj pozycje wycofane”, to jeden `if ... continue` w pętli, bez rozważania, jak wpłynie na flagę i zmienną wyniku.

## Pytanie kontrolne

Dlaczego przeniesienie zapisu do dziennika do bloku `finally` nie jest refaktoryzacją, choć wszystkie testy ścieżek bez wyjątku nadal przechodzą?
