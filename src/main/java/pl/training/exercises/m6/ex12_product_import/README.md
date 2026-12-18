# m6/ex12 – Dwa importery katalogu z tym samym przebiegiem i różną regułą ceny

**Do sceny:** m6/s12 · **Slajdy:** 6.12 i 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Form Template Method (Extract Method, Pull Up Method, metody abstrakcyjne i haki)
**Kod:** `start/CsvProductImporter.java`, `start/JsonProductImporter.java` · kontrakt (nie zmieniaj): `ProductImport`, `ProductStore`, konstruktory `(ProductStore)` obu importerów
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex12_product_import.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Katalog sklepu przyjmuje produkty z dwóch źródeł: CSV z hurtowni i JSON Lines z marketplace'u. Oba importery dziedziczą po `ProductImporter`, który trzyma tylko referencję do katalogu. Każdy ma własną kopię całego przebiegu: parsowanie → walidacja → zapis (`upsert`) → podsumowanie `imported N, rejected M`.

Dział katalogu chce dodać trzecie źródło (XML od producenta) i nową regułę walidacji: SKU nie może zawierać spacji. Dziś to trzecia kopia i zmiana w trzech miejscach.

Kopie już się różnią:

- CSV pomija pierwszą linię (nagłówek) i przycina pola, a JSON nie;
- CSV odrzuca cenę 0, a JSON ją przyjmuje. Nikt nie wie, czy to celowe (gratisy z marketplace'u?), czy błąd.

## Zadanie

Wprowadź Metodę szablonową: `ProductImporter.importFrom` jako `final`, a podklasy dostarczają tylko to, czym formaty się różnią.

Nie zmieniaj:

- podsumowania ani kolejności zapisów,
- reguły ceny 0 w żadnym z formatów (to decyzja właściciela reguły, nie Twoja),
- konstruktorów importerów.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Wypisz różnice między kopiami** (na kartce albo w komentarzu) i przypisz każdej status: przypadkowa, celowa, niejasna.
   **Dlaczego:** kopie rzadko są identyczne. Bez tej listy łatwo „ujednolicić” regułę, która należy do jednego formatu.
2. **Wyodrębnij w obu klasach te same metody:** `records(String)` (rekordy bez nagłówka i pustych linii) oraz `parse(String)` (rekord → wiersz albo pusty wynik). Nazwij zmienne tak samo (`imported`, `rejected`).
   **Dlaczego:** metoda główna musi mieć w obu klasach identyczną treść, zanim przeniesiesz ją w górę.
3. **Zadeklaruj `records` i `parse` jako abstrakcyjne w `ProductImporter`.** Regułę ceny 0 zamień na hak, np. `allowsFreeProducts()` z wartością domyślną `false`, nadpisany w JSON.
   **Dlaczego:** różnica o niejasnym statusie nie znika. Dostaje nazwę i jedno miejsce, w którym właściciel reguły może ją rozstrzygnąć.
4. **Przenieś `importFrom` do `ProductImporter` jako `final`** razem z walidacją i podsumowaniem. Usuń kopie z podklas.
   **Dlaczego:** przebieg jest teraz jeden. Reguła „SKU bez spacji” to jedna zmiana w klasie bazowej.

## Na co uważać

- **Cena 0.** Wspólna walidacja wzięta z CSV usuwa gratisy z JSON (`Json.zeroPriceIsAccepted`), a wzięta z JSON przepuszcza zera w CSV (`Csv.zeroPriceIsRejected`).
- **Nagłówek.** Wspólne `records()` pomijające pierwszą linię gubi pierwszy produkt w JSON (`Json.firstLineIsData`). Bez pomijania nagłówek CSV liczy się jako odrzucony (`Csv.headerAndBlankLinesAreIgnored`).
- **Przycinanie.** CSV przycina nazwę, JSON nie (`Json.nameIsNotTrimmed`). To szczegół formatu i należy do `parse`, nie do kroku wspólnego.
- **Hak nie wołany z konstruktora.** `allowsFreeProducts()` wywołuj w `importFrom`, nie w konstruktorze `ProductImporter`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `importFrom` jest `final` i istnieje tylko w `ProductImporter`.
- Podklasy zawierają tylko konstruktor, `records`, `parse` i ewentualnie hak.

## Rozwiązanie

Rozwiązanie jest w `solution/`. Zwróć uwagę na dwie rzeczy:

- `ProductRow` to pakietowy rekord pośredni. Dzięki niemu walidacja jest jedna, a format zna tylko `parse`.
- Hak `allowsFreeProducts()` w `JsonProductImporter` ma komentarz „do decyzji właściciela reguły”. Jego usunięcie to zmiana zachowania: osobny commit i osobny test.
