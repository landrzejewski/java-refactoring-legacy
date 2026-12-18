# m4/ex03 – Rezerwacje magazynowe: pośrednicy, których nie wolno wkleić bez myślenia

**Do sceny:** m4/s03 · **Slajdy:** 4.3
**Technika:** wklejenie zmiennej / Inline Variable, wklejenie metody / Inline Method
**Kod:** `start/ReservationService.java`, `start/StockPolicy.java`, `start/PerishableStockPolicy.java` · kontrakt (nie zmieniaj): `Reservations`, `ReorderPolicy`, `OrderItem`, `StockItem`, bezargumentowe konstruktory
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex03_reservations.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Magazyn rezerwuje towar pod zamówienia (`List<Integer>` numerów SKU) i zwalnia rezerwację przy anulowaniu pozycji. Osobna polityka decyduje, kiedy zamówić towar u dostawcy. Towary krótkoterminowe (nabiał, pieczywo) mają własną regułę w podklasie.

Przegląd kodu wskazał trzy „zbędne” elementy: prywatną metodę `release`, zmienną `low` i metodę `isLowStock`. Zespół chce je usunąć, zanim zacznie dalsze zmiany w rezerwacjach.

## Zadanie

Wklej to, co da się wkleić bez zmiany zachowania. Zostaw to, czego wkleić nie wolno, i zapisz w komentarzu do commita dlaczego.

## Kroki

1. **Zmienna `low`.** ⌥⌘N.
   **Dlaczego:** wyrażenie nie ma skutków ubocznych i jest użyte raz, a nazwa niczego nie dodaje.
2. **Czy `isLowStock` jest nadpisywana?** Sprawdź ⌥F7 albo ikoną w marginesie. Jest (`PerishableStockPolicy`), więc **zostaje**.
   **Dlaczego:** wklejenie wersji bazowej sprawi, że obiekty podklasy wykonają kod bazowy (slajd „Ograniczenia wklejenia metody”).
3. **Prywatne `release(Integer sku)`.** Wklej do `cancel`. Zanim uruchomisz testy, spójrz na typ argumentu w miejscu wywołania.
   **Dlaczego:** parametr typu `Integer` wybierał `remove(Object)`. Po wklejeniu argumentem jest `item.sku()` typu `int`, a kompilator bez ostrzeżenia wybierze `remove(int index)`. Zachowaj wybór jawnie: `Integer.valueOf(item.sku())`.

## Na co uważać

- **Typ parametru wybiera przeciążenie** tak samo jak typ zmiennej. Wklejenie metody to też wklejenie jej parametrów. Łapią to `cancelRemovesSkuNotIndex` i `cancelOfUnknownSkuChangesNothing` (sprawdzone: `[5, 2]` i `[5]` zamiast `[5, 7]`).
- **Metoda nadpisywana.** Łapie to `perishablePolicyUsesOverriddenRule`.
- **`synchronized` i `@Transactional`.** Gdyby `release` było `synchronized`, wklejona treść wykonałaby się bez blokady. Testy jednowątkowe tego nie wykryją, więc sprawdza się to przy czytaniu sygnatury.

## Gotowe, gdy

- `StartTest` jest zielony.
- `release` i `low` zniknęły, a `isLowStock` została.
- W `cancel` wybór `remove(Object)` widać w kodzie.

## Rozwiązanie

`solution/`. `PerishableStockPolicy` jest bez zmian. Javadoc `StockPolicy` mówi, dlaczego `isLowStock` została.
