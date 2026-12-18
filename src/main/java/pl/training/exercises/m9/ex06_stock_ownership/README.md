# m9/ex06 – Tabela stanów magazynowych, do której piszą wszyscy

**Do sceny:** m9/s06 · **Slajdy:** 9.6 (oraz 9.3: interfejs modułu)
**Technika:** właściciel tabeli, odczyt przez model opublikowany
**Kod:** `start/Database.java`, `start/orders/OrderService.java`, `start/returns/ReturnService.java`, `start/reports/StockReport.java`, `start/StoreApp.java` · kontrakt (nie zmieniaj): `StoreOperations`, konstruktor `StoreApp()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex06_stock_ownership.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Tabelę `stock` (kolumny `sku`, `name` i `on_hand`) obsługuje kilka miejsc naraz:

- **zamówienia** zmniejszają stan;
- **zwroty** go zwiększają;
- **panel administratora** w `StoreApp` dodaje wiersze;
- **raport** czyta kolumny wprost.

Nikt nie jest właścicielem tej tabeli. Magazyn chce wprowadzić rezerwacje, czyli osobną kolumnę „zarezerwowane”, bo stan fizyczny i dostępny przestaną być tym samym. Dziś oznacza to zmianę czterech miejsc, które nie importują się nawzajem. `SourceDependencies` nie pokaże żadnego z nich.

## Zadanie

Utwórz moduł `inventory`, który jako jedyny zna tabelę `stock`:

- reszta modułów korzysta z jego operacji dziedzinowych;
- raport czyta opublikowany rekord `StockLevel(sku, name, available)`.

Nie zmieniaj kontraktu, komunikatów błędów ani zachowania (zobacz testy).

## Kroki

Po każdym kroku uruchom testy.

1. **Utwórz `inventory.Inventory` z operacjami `register`, `reserve`, `restock` i `levelOf`.** Nie dodawaj `findRow` ani `update`.
   **Dlaczego:** interfejs złożony z `find`, `save` i `update` daje dostęp do tabeli pod inną nazwą i niczego nie ukrywa (slajd 9.3).
2. **Zapisy przez właściciela.** Przełącz najpierw zamówienia, potem zwroty, a na końcu `StoreApp.addProduct`. Moduł, który przestał znać tabelę, usuń ze stanu bazowego w `StartTest.modulesKnowingStockTable()` (zapadka wymaga usunięcia naprawionego wpisu).
   **Dlaczego:** niekontrolowane zapisy psują dane, więc idą pierwsze (slajd 9.6, krok 1).
3. **Odczyty przez model opublikowany.** Dodaj `StockLevel` i `levels()`. Raport i `StoreApp.onHand` czytają rekordy, a nie kolumny. Usuń `reports` ze stanu bazowego.
   **Dlaczego:** od teraz zmiana kolumn w `stock` dotyczy tylko magazynu (krok 2 ze slajdu).
4. **Usuń nadpisanie `modulesKnowingStockTable()` ze `StartTest`.** Stan bazowy jest już pusty, czyli równy wartości docelowej z klasy kontraktu.

## Na co uważać

- **Wszystko albo nic.** Start sprawdza wszystkie pozycje zamówienia, zanim zmieni stan którejkolwiek. Pętla `inventory.reserve(sku, qty)` po pozycjach pobierze kubki, zanim okaże się, że brakuje herbaty. Rezerwacja przyjmuje całe zamówienie. Wykrywa to `missingSecondLineChangesNothing`.
- **Granica `<`.** Zamówienie dokładnie całego stanu jest dozwolone. Zmiana warunku na `<=` przy przenoszeniu je zablokuje. Wykrywa to `orderWholeStock`.
- **Czyja to reguła?** O tym, że towar uszkodzony nie wraca do sprzedaży, decydują zwroty. Magazyn tylko zmienia stan. Nie przenoś warunku `damaged` do `Inventory`, bo stałby się wtedy parametrem logicznym sterującym (punkt 7.11). Testy tego nie rozstrzygną. To pytanie do przeglądu.
- **Nieznany produkt przy zwrocie uszkodzonym** rzuca wyjątek także w start. Rozwiązanie, które przy `damaged` nic nie woła, zmieni zachowanie. Wykrywa to `unknownProductReturn`.
- **Wiersz w przebraniu.** `Inventory` zwracające `Map<String, Object>` przejdzie zapadkę nazwy tabeli, ale nie zapadkę kolumn (`onlyInventoryKnowsStockColumns`).

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Literałów `"stock"` i `"on_hand"` nie ma w `orders`, `returns` ani `reports`.
- Inne moduły używają z magazynu tylko `Inventory` i `StockLevel` (`modulesUseOnlyInventoryInterface`).

## Rozwiązanie

Rozwiązanie jest w `solution/`. Zwróć uwagę na trzy rzeczy:

- `Inventory.reserve(LinkedHashMap)` najpierw sprawdza całość, a potem zmienia stan. Kolejność „sprawdź wszystko, potem zmień” trafiła do właściciela danych.
- `ReturnService` decyduje o ponownej sprzedaży, a magazyn tylko liczy.
- Kolumnę „zarezerwowane” można teraz dodać wewnątrz `Inventory`, bez zmian w innych modułach. Zmieni się wtedy tylko sposób liczenia `StockLevel.available()`.
