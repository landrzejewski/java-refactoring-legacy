# m7/ex10 – WarehouseManager: magazyn w jednej klasie, a dział zakupów czeka na zmianę

**Do sceny:** m7/s10 · **Slajdy:** 7.10
**Technika:** stopniowy podział klasy Bóg: test charakteryzujący, Extract Class, Move Method, Move Field
**Kod:** `start/WarehouseManager.java` · kontrakt (nie zmieniaj): `Warehouse`, `Mailbox`, `StockJournal`, konstruktor `WarehouseManager(Mailbox, StockJournal)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex10_warehouse_manager.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`WarehouseManager` obsługuje cały magazyn:

- kartotekę produktów (tablice `Object[]`, koszty w `double`);
- przyjęcia dostaw;
- kompletację zamówień;
- inwentaryzację;
- zamówienia uzupełniające u dostawców (mail i wpis w dzienniku);
- raport stanów i wartości.

Reguła zamówień uzupełniających („gdy stan spadnie poniżej minimum, zamów do poziomu maksymalnego w pełnych opakowaniach, najwyżej jedno otwarte zamówienie na produkt”) jest wklejona dwa razy: w `pick` i w `stocktake`. Zamknięcie zamówienia po dostawie siedzi w `receive`.

Dział zakupów zgłosił następną zmianę: dostawcy z długim czasem dostawy mają dostać wyższy próg. Dziś trzeba ją wprowadzić w trzech metodach klasy, która zajmuje się wszystkim.

## Zadanie

Wydziel zamówienia uzupełniające do klasy `ReorderPolicy` tak, żeby `WarehouseManager` został fasadą o niezmienionym interfejsie i delegował. Samej zmiany progów dla dostawców **nie** rób.

Nie zmieniaj:

- treści maili i wpisów w dzienniku;
- kolejności skutków;
- typów (`Object[]`, `double`);
- metod publicznych i konstruktora.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Przeczytaj golden master `approved/m7-ex10-warehouse.txt`.** Zaznacz linie, które pochodzą z reguły zamówień: `mail ...`, `journal REORDER ...`, `journal REORDER-CLOSED ...`.
   **Dlaczego:** to test charakteryzujący (krok 1 kampanii). Rejestruje wyniki, pocztę i dziennik w kolejności, więc pokaże każde przesunięcie.
2. **Wybierz część do wydzielenia.** Odpowiedz sobie, dlaczego `ReorderPolicy`, a nie np. raport.
   **Dlaczego:** najlepszy kandydat to część, której dotyczy najbliższa zmiana i która ma najmniej powiązań z resztą (slajd 7.10, krok 2). Raport się nie zmienia, więc jego wydzielenie dziś nic nie daje.
3. **Utwórz `ReorderPolicy` z polem `pendingReorders` (Move Field)** oraz pocztą i dziennikiem w konstruktorze. `WarehouseManager` tworzy ją w swoim konstruktorze.
   **Dlaczego:** zbiór otwartych zamówień należy wyłącznie do tej reguły. Raport potrzebuje go tylko do odczytu.
4. **Przenieś blok z `pick` bez zmian (Move Method)** jako metodę `ReorderPolicy`. Wywołanie zostaje dokładnie w miejscu bloku, po zapisie ruchu w dzienniku. Uruchom testy.
5. **Zastąp drugą kopię w `stocktake` wywołaniem tej samej metody.** Uruchom testy. Potem przenieś zamknięcie zamówienia z `receive`.
   **Dlaczego:** każde przeniesienie to jeden przebieg testów. Gdy coś pęknie, wiadomo, który ruch to zrobił.

## Na co uważać

- **Kolejność skutków.** Ruch: wywołanie reguły przed `journal.record("OUT ...")`. Mail i wpis REORDER wyprzedzają ruch. Łapią to `pickEffectsInOrder` i golden master.
- **Nowa funkcja w tym samym kroku.** Ruch: „skoro już jest osobna klasa”, zamawianie dokładnie brakującej ilości albo dodanie progów dostawców. Łapią to `reorderRoundsUpToFullPacks` i golden master. Zmiana reguły to osobny commit z własnym testem.
- **`double` → `BigDecimal` przy przenoszeniu.** Raport wypisuje `wartosc: 417.99999999999994`. Ruch „przy okazji” zmieni ten tekst. Łapią to `reportKeepsDoubleTotal` i golden master.
- **Zbyt drobny podział.** Nie twórz osobnych klas na „wylicz ilość” i „wyślij mail”. Granica przebiega tam, gdzie zmienia się źródło zmian: dział zakupów.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone, a golden master się nie zmienił.
- Reguła zamówień uzupełniających występuje w kodzie raz, w `ReorderPolicy`.
- `WarehouseManager` nie ma pola `pendingReorders` ani bezpośrednich wywołań `mailbox`.
- Metody publiczne `WarehouseManager` są takie same jak w start.

## Rozwiązanie

Rozwiązanie jest w `solution/`. `ReorderPolicy` ma dwie metody: `afterStockChange` (dawne dwie kopie z `pick` i `stocktake`) i `afterDelivery` (dawny blok z `receive`). Obie są wołane w tych samych miejscach, w których stał kod. Kod przeniesiono dosłownie, łącznie z indeksami `Object[]`. Typ dla wiersza kartoteki to następny sensowny krok, ale osobny.
