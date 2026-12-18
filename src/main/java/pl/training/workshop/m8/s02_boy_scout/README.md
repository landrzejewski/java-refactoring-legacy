# m8/s02 – Lista pakowania z „prezentem”: porządki tylko tam, gdzie dotyka zadanie

**Slajdy:** 8.2 (Zasada harcerza (Boy Scout Rule) · Zakres porządków w ramach zadania)
**Technika:** zasada harcerza / Boy Scout Rule (R. C. Martin), Rename Variable, Extract Method, Remove Dead Code, zastąpienie pętli wywołaniem biblioteki (Fowler: Replace Loop with Pipeline)
**Kod:** `start/PackingListPrinter.java` · kontrakt (nie zmieniaj): `PackingLists`, `PackingOrder`, `PackingItem`, konstruktor `PackingListPrinter()`
**Test:** `scripts/warsztat.sh test m8/s02` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Zasada harcerza mówi: kod zmieniany w ramach zadania zostaw trochę lepszym, niż go zastałeś. Dług techniczny kosztuje tylko tam, gdzie kod jest czytany i zmieniany. Według danych Tornhilla zmiany skupiają się w niewielkiej części kodu (hotspoty), więc porządki przy okazji zadań trafiają tam, gdzie dają najwięcej.

Zasada ma granice:

- dotyczy tylko kodu, którego dotyczy zadanie;
- obejmuje tylko zmiany, które nie zmieniają zachowania;
- zakres ma być na tyle mały, żeby nie utrudniał przeglądu.

| Mieści się w zasadzie harcerza | Wymaga osobnego zadania |
| --- | --- |
| zmiana nazwy w zmienianym kodzie | zmiana publicznego interfejsu |
| wyodrębnienie metody | zmiana reguły biznesowej |
| usunięcie lokalnego powtórzenia | zmiana formatu danych lub wydruku |
| pętla → metoda biblioteczna o identycznym działaniu | aktualizacja bibliotek |
| usunięcie martwego kodu w zmienianej klasie | porządki w modułach innych zespołów |

Częste nadużycie: zmiana, która wygląda na porządkową, a zmienia funkcję. Przykłady to posortowanie listy na wydruku albo ujednolicenie wielkości liter. Porządki idą do **osobnego commitu, przed commitem z funkcją**.

## Sytuacja

Zadanie: magazyn ma widzieć na liście pakowania, że zamówienie trzeba zapakować na prezent. Dane (`PackingOrder.giftWrap`) już są. Metoda, którą trzeba zmienić, wygląda tak:

```java
public String print(PackingOrder o) {
    StringBuilder sb = new StringBuilder();
    ...
    String s = "";
    for (int k = 0; k < o.items().size(); k++) {
        if (k > 0) {
            s = s + ", ";
        }
        s = s + o.items().get(k).sku();
    }
    ...
    if (PRINT_WEIGHT) {
        sb.append("Waga: ?\n");
    }
```

Nazwy `o`, `sb`, `n` i `s` nic nie mówią. Separator jest powtórzony, jest martwa flaga wagi i nieużywana metoda `oldHeader`. Nie widać, gdzie dopisać nową linię.

## Kroki

0. **Przeczytaj `PackingListContractTest` i zatwierdzony wydruk `src/test/resources/approved/m8-s02-packing-list.txt`.** Wydruk jest bajtowym kontraktem dla magazynu. Kod musi go odtworzyć co do spacji.
1. **Rename i Extract Method w dotykanej metodzie (`step1`).** Nazwy zmieniają się na `order`, `out`, `item`, `skuList` i `totalQuantity`. Powstają metody `appendHeader`, `appendItems` i `appendSummary`. Sumowanie sztuk wychodzi z pętli drukującej pozycje do `appendSummary` (osobna pętla). Powtórzony separator staje się stałą `SEPARATOR`.
   **Dlaczego:** to porządki z lewej kolumny tabeli, ograniczone do kodu, który zadanie zmienia. Wydruk jest bajt w bajt ten sam.
2. **Martwy kod i pętla (`step2`).** Znikają `PRINT_WEIGHT`, `oldHeader` i nieaktualny `TODO`. Pętla sklejająca SKU zamienia się w `String.join(", ", skus)`, a suma sztuk w `mapToInt(...).sum()`.
   **Dlaczego:** `String.join` działa identycznie jak pętla, także dla jednej pozycji i pustej listy. Martwy kod w zmienianej klasie mieści się w zasadzie harcerza.
3. **Funkcja (`step3`).** Jeśli `order.giftWrap()`, na końcu pojawia się linia `Pakowanie na prezent: TAK`. To już nie refaktoryzacja, tylko osobny commit z osobnym testem (`Step3Test.giftWrapAddsLineAtTheEnd`).
   **Dlaczego:** po porządkach nowa funkcja to dwie linie w oczywistym miejscu. Commit z funkcją da się cofnąć bez cofania porządków.

Kroki 1–2 to commit (albo dwa) „porządki”. Krok 3 to commit „funkcja”. W tej kolejności.

## Na co uważać

- **Sortowanie pozycji „dla porządku”.** Pozycje są w kolejności trasy zbierania w magazynie, a posortowanie ich zmienia pracę magazyniera. Łapią to `itemsKeepOrderOfOrder` i golden master.
- **Ujednolicenie wielkości liter**, np. `toUpperCase()` nazwiska (tak jak `oldHeader` robi z numerem zamówienia) albo „ładne” `Anna Nowak-Kowalska`. To zmiana wydruku. Łapie to `customerNameKeepsOriginalCase`.
- **„Identyczna” metoda biblioteczna, która nie jest identyczna.** `Collectors.joining(",")` bez spacji, `toString()` listy (`[MUG-1, BOOK-1]`) albo separator na końcu dają inny wydruk. Łapią to golden master i `skuListEdgeCases` (jedna pozycja, pusta lista).
- **Porządki poza zakresem.** Kusi zmiana sygnatury `print`, przeniesienie formatowania do wspólnej klasy innego zespołu albo zamiana `String.format` na nowy format kolumn. To osobne zadania.
- **Funkcja w commicie porządkowym.** Gdyby linia o prezencie pojawiła się w `step1`, kontrakt porządków nie odróżniłby refaktoryzacji od zmiany funkcji. Dlatego test funkcji jest tylko w `Step3Test`.

## Testy

- `PackingListContractTest` (abstrakcyjny) to golden master `m8-s02-packing-list.txt`, wspólny dla start i wszystkich kroków. Do tego osobne testy pułapek:
  - kolejność pozycji;
  - wielkość liter;
  - przypadki brzegowe listy SKU;
  - brak linii o prezencie, gdy `giftWrap` jest fałszywe.
- `Step3Test` dodaje test nowej funkcji. Pozostałe podklasy tylko tworzą drukarkę.

## Efekt

Następna zmiana wydruku, np. numer regału przy pozycji, to jedna linia w `appendItems`. Porządki zostały w historii jako osobny commit, który recenzent ocenił według kryterium „nic się nie zmieniło”. Funkcję ocenił według kryterium „czy działa zgodnie z zadaniem”.

## Pytanie kontrolne

Dlaczego „posortowałem listę, żeby była czytelniejsza” nie mieści się w zasadzie harcerza, choć nie zmienia ani jednej reguły biznesowej w kodzie?
