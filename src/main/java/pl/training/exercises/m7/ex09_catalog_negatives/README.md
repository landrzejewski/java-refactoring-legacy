# m7/ex09 – Katalog, w którym „niedostępny” i „niepodlegający rabatom” trzeba odwracać w głowie

**Do sceny:** m7/s09 · **Slajdy:** 7.9
**Technika:** Remove Double Negative; Rename Method, Safe Delete (Fowler)
**Kod:** `start/Catalog.java`, `start/Product.java`, `start/Invoice.java` · kontrakt (nie zmieniaj): `CatalogOperations`, konstruktor `Catalog()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex09_catalog_negatives.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Katalog sprawdza dostępność przez `!product.isNotAvailable()`, a rabaty przez `!product.isNotDiscountable()`. Dział e-commerce chce nowej reguły: „produkty dostępne i objęte rabatami pokazuj w sekcji promocji”. Na dziś oznacza to warunek `!p.isNotAvailable() && !p.isNotDiscountable()`.

Pole `notDiscountable` przychodzi z systemu magazynowego, a klucz `notDiscountable` wychodzi w JSON do porównywarki cen.

## Zadanie

Nadaj pojęciom w `Product` nazwy twierdzące (`isAvailable`, pole `discountable`), a zaprzeczenia przenieś do miejsc użycia.

Nie zmieniaj:

- żadnej odpowiedzi katalogu (`CatalogContractTest`);
- formatu JSON;
- parametru `notDiscountable` w `addProduct`, bo to format danych z magazynu.

## Kroki

1. **Dodaj `isAvailable()` zwracające `!isNotAvailable()`.**
   **Dlaczego:** nowa metoda jest od razu dokładnym zaprzeczeniem starej, także na granicy, bo nie ma własnej implementacji.
2. **Przełącz wywołania po jednym:** `canAddToCart` i `outOfStock`. Uruchom testy po każdym.
   **Dlaczego:** `!x.isNotAvailable()` staje się `x.isAvailable()`, a `x.isNotAvailable()` staje się `!x.isAvailable()`. Każda zamiana jest mechaniczna i sprawdzalna.
3. **Przenieś regułę do `isAvailable()` i usuń `isNotAvailable()` (Safe Delete).**
   **Dlaczego:** reguła ma jedną definicję, zapisaną bez zaprzeczenia.
4. **Pole `notDiscountable` → `discountable` razem z odwróceniem wartości** w konstruktorze `Product` i w każdym odczycie (`price`, `productJson`). Metoda `isNotDiscountable()` → `isDiscountable()`.
   **Dlaczego:** sama zmiana nazwy się skompiluje i odwróci znaczenie danych. Nazwa i wartość zmieniają się w jednym kroku.
5. **Zostaw `Invoice.isUnpaid()`.**
   **Dlaczego:** „nieopłacona” to termin księgowości, którego używają ludzie. Nazwa przecząca jest tu właściwa (slajd 7.9).

## Na co uważać

- **Granica:** dokładnym zaprzeczeniem `stock <= 0` jest `stock > 0`. Naiwne `stock >= 0` uzna produkt z zerowym stanem za dostępny. Wyłapie to `availabilityBoundary`.
- **Zmiana nazwy pola bez odwrócenia** wyłapie `notDiscountableKeepsPrice`: telefon wyłączony z rabatów nagle tanieje.
- **JSON to format danych.** Klucz zostaje `notDiscountable`, a wartość to `!discountable`. Zmiana klucza to migracja według schematu rozszerz i zwęź (slajd 8.6), a nie część tej refaktoryzacji. Wyłapie to `jsonFormatUnchanged`.
- **Nie „poprawiaj” `isUnpaid()` na `!isPaid()`.** Nie zmienia to zachowania, ale oddala kod od języka dziedziny. `SolutionTest` sprawdza, że `isUnpaid` zostało.

## Gotowe, gdy

- `CatalogContractTest` przechodzi dla Twojego kodu.
- `Product` nie ma metod ani pól z `not` w nazwie, a `Invoice` nadal ma `isUnpaid()`. Te kryteria sprawdzają testy strukturalne w `SolutionTest`, które możesz skierować na swój pakiet.

## Rozwiązanie

`solution/Product.java` i `solution/Catalog.java`. Zwróć uwagę na dwie rzeczy:

- konstruktor `Product` nadal przyjmuje `notDiscountable`, bo tak przychodzą dane, i odwraca wartość w jednym miejscu;
- `productJson` wypisuje `!product.isDiscountable()` pod starym kluczem.
