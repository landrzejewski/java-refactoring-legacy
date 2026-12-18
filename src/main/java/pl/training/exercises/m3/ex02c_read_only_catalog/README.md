# m3/ex02c – Migawka katalogu partnera, która „jest” katalogiem

**Do sceny:** m3/s02c · **Slajdy:** 3.2 (Zasada podstawienia Liskov · warunki wstępne, końcowe i niezmienniki · przykład naruszenia kontraktu)
**Technika:** Extract Interface (Fowler), usunięcie dziedziczenia, test kontraktowy
**Kod:** `start/Catalog.java`, `start/ReadOnlyCatalog.java`, `start/Shop.java` · kontrakt (nie zmieniaj): `Catalogs`, `EditableView`, konstruktor `Shop()`, `CatalogTypes.editableSubtypes(Map)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex02c_read_only_catalog.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Sklep pokazuje własny katalog i migawki katalogów partnerów. Ceny partnera ustala partner, a sklep ich nie zmienia. Ktoś zrobił z migawki podklasę `Catalog`, bo „też ma ceny”. W efekcie:

- `ReadOnlyCatalog.changePrice` rzuca `UnsupportedOperationException`;
- promocja w `Shop.discountAll` omija migawki przez `instanceof ReadOnlyCatalog`.

Dział zakupów planuje kolejny rodzaj katalogu: „ceny zatwierdzane przez dostawcę”. Każdy klient `Catalog` będzie musiał o nim wiedzieć.

## Zadanie

Podziel typy według zdolności tak, żeby żaden podtyp nie łamał kontraktu `changePrice`, a promocja nie sprawdzała konkretnych klas. Zachowanie i komunikaty zostają.

## Kroki

1. **Uruchom testy i przeczytaj `EditableContract`.** W `start` hook `knownViolations()` zawiera `ReadOnlyCatalog`. Test potwierdza, że naruszenie istnieje: migawka odrzuca każdą cenę, także taką, którą katalog przyjmuje.
   **Dlaczego:** naruszenie LSP nazywamy jawnie, zamiast je ukrywać. Test kontraktowy obejmie każdy przyszły podtyp.
2. **Extract Interface `CatalogView`** (`name`, `price`, `skus`). Niech `Catalog` go implementuje.
   **Dlaczego:** to zdolność wspólna dla wszystkich katalogów. Klienci, którzy tylko czytają ceny, zależą od niej.
3. **`EditableCatalog extends CatalogView`** z kontraktem `changePrice` w Javadoc. Migawka przestaje dziedziczyć po `Catalog` i implementuje tylko `CatalogView`. Popraw `CatalogTypes` i wyczyść `knownViolations()` w `StartTest`.
   **Dlaczego:** typ mówi prawdę o zdolnościach, a kompilator nie pozwoli przecenić migawki.
4. **Promocja bez `instanceof`.** `Shop` trzyma osobną listę katalogów, które może zmieniać.
   **Dlaczego:** nowy rodzaj katalogu nie zmieni `discountAll`. LSP przywraca OCP.

## Na co uważać

- **Usunięcie `instanceof` bez zmiany hierarchii.** Test `discountsOnlyOwnCatalog` skończy się `UnsupportedOperationException`. Migawka jest na liście jako pierwsza właśnie po to.
- **Pusta metoda zamiast wyjątku.** `changePrice` w migawce, które nic nie robi, osłabia warunek końcowy, bo cena się nie zmienia. Wykryje to test `newPriceIsVisible`, zarówno z migawką w hooku `knownViolations()` (brak oczekiwanego wyjątku), jak i bez niej (cena bez zmian).
- **Ten sam wyjątek przy złej cenie** (`price must be positive: 0`). Podtyp nie może zgłaszać innego rodzaju błędu niż typ bazowy.
- **Reguła historii (Liskov, Wing).** W rozwiązaniu migawka partnera (`PartnerFeed`) jest niezmienna (`Map.copyOf`). Gdyby ktoś zrobił podklasę migawki z metodą zmieniającą ceny, złamałby regułę historii. Klient migawki ma prawo założyć, że jej ceny się nie zmieniają.

## Gotowe, gdy

- `StartTest` jest zielony z pustym `knownViolations()`.
- W `Shop` nie ma `instanceof`, a migawka partnera nie dziedziczy po katalogu własnym.

## Rozwiązanie

`solution/`: `CatalogView`, `EditableCatalog`, `OwnCatalog`, `PartnerFeed` i `Shop` z listą `editable`. `CatalogTypes` w rozwiązaniu nie może zawierać migawki. Próba jej dopisania nie skompiluje się, i właśnie o to chodzi.
