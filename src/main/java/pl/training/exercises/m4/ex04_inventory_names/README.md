# m4/ex04 – Stany magazynowe `WhInvSvc`: skróty, trzy nazwy towaru i kolumna CSV

**Do sceny:** m4/s04 · **Slajdy:** 4.4
**Technika:** zmiana nazwy / Rename, Change Function Declaration (wariant migracyjny)
**Kod:** `start/WhInvSvc.java`, `start/StkRec.java`, `start/PickingModule.java` · kontrakt (nie zmieniaj): `InventoryApi`, `Picking`, `CsvExport`, `CsvColumn`, konstruktory `WhInvSvc()` i `PickingModule(WhInvSvc)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex04_inventory_names.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Magazyn ma serwis stanów `WhInvSvc`. Towar nazywa się w nim raz `art`, raz `prod`, raz `item`, a raz `a`. Mapa nazywa się `m`, a rekord `r`. Publiczne `chk` wołają zespoły sklepu i marketplace'u. Hurtownia danych co noc pobiera `exportCsv()` i czyta kolumny po nazwie z nagłówka `qty;sku`.

Nowa osoba w zespole ma dodać rezerwacje i nie potrafi odczytać, co robi `take` i czym jest `r.qty`.

## Zadanie

Popraw nazwy w kolejności lokalne → prywatne → publiczne. Publiczne `chk` ma dostać nową nazwę `isAvailable` z okresem przejściowym. Pole `qty` ma się nazywać `quantity`, ale nagłówek CSV ma zostać `qty;sku`.

## Kroki

1. **Lokalne.** ⇧F6 na `q`, `r`, `a`: `quantity`, `stock`, `sku`.
   **Dlaczego:** zasięg jednej metody, zero ryzyka. Każda poprawiona nazwa ułatwia następne.
2. **Jedno pojęcie towaru.** `art`, `prod`, `item` → `sku` wszędzie (tak jak `a` w kroku 1). Pole `m` → `stockBySku`, metoda prywatna `get` → `stockOf`, metoda pakietowa `take` → `release`, klasa pakietowa `StkRec` → `StockRecord`.
   **Dlaczego:** elementy prywatne i pakietowe widzi tylko ten pakiet, więc IDE zmienia wszystkie użycia.
3. **Publiczne `chk`.** Dodaj `isAvailable` z treścią `chk`. `chk` niech deleguje i dostanie `@Deprecated`. Przełącz `PickingModule` na nową nazwę.
   **Dlaczego:** zespoły spoza magazynu nadal wołają `chk` (test `chkStillWorks`). Usunięcie to osobny krok, gdy nie będzie wywołań.
4. **Pole `qty`.** Najpierw `@CsvColumn("qty")`, testy, dopiero potem ⇧F6 na `quantity`.
   **Dlaczego:** `CsvExport` czyta nazwy pól przez refleksję, a IDE tego nie widzi.

## Na co uważać

- **Nagłówek CSV.** Zmiana nazwy pola bez `@CsvColumn` daje nagłówek `quantity;sku`. Łapie to `csvHeaderIsStable` (sprawdzone na kopii rozwiązania).
- **Nazwa klasy `WhInvSvc`.** Jest publiczna i używana w konstruktorach klientów. Jej zmiana wymaga okresu przejściowego jak dla metody, więc w tym ćwiczeniu zostaje.
- **Kolejność.** Zmiana nazw publicznych na początku oznacza okres przejściowy dla nazw, które za chwilę i tak zmienisz jeszcze raz.

## Gotowe, gdy

- `StartTest` jest zielony.
- W kodzie nie ma nazw jednoliterowych poza indeksami pętli. Towar nazywa się zawsze `sku`.
- `chk` deleguje do `isAvailable` i jest `@Deprecated`, a `PickingModule` woła `isAvailable`.

## Rozwiązanie

`solution/`. `SolutionTest` ma dodatkowy test `publicRenameUsesTransitionPeriod`, który sprawdza nową nazwę i `@Deprecated` na starej. `StockRecord` zmienił nazwę bez okresu przejściowego, bo jest pakietowy.
