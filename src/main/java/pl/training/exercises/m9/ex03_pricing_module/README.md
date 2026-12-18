# m9/ex03 – Katalog i koszyk czytają tabelę cen: moduł cen z modelem opublikowanym

**Do sceny:** m9/s03 · **Slajdy:** 9.3
**Technika:** Move Class do pakietów obszarów, wejście modułu z operacjami dziedzinowymi, model opublikowany (`PriceQuote`), ograniczenie widoczności, lista dozwolonych typów z zapadką
**Kod:** `start/` (pakiety `model`, `repository`, `service`) · kontrakt (nie zmieniaj): `Storefront`, publiczny konstruktor `StoreApp()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex03_pricing_module.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział cen prowadzi cennik i promocje. Strona produktu (`ProductService`) i koszyk (`CartService`) czytają publiczną `PriceRepository` wprost. Każda z tych usług sama rozstrzyga, czy promocja obowiązuje:

```java
if (row.getPromoPrice() != null && !today.isAfter(row.getPromoLastDay())) { ... }
```

Dział cen chce wprowadzić promocje godzinowe i ceny dla klientów firmowych. Dziś oznacza to zmianę katalogu, koszyka i każdego przyszłego miejsca, które sięgnie po `PriceRow`. Z pakietów technicznych nie widać nawet, kto korzysta z cen.

## Zadanie

Podziel kod na moduły `catalog`, `cart` i `pricing`. Moduł `pricing` ma być jedynym właścicielem tabeli cen i reguły promocji. Katalog i koszyk mają dostawać od niego niezmienny `PriceQuote` (cena obowiązująca danego dnia).

Nie zmieniaj kontraktu `Storefront`, konstruktora `StoreApp()` ani tekstów na stronie produktu.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Przenieś klasy do pakietów `catalog`, `cart`, `pricing` bez zmiany treści** (Move Class w IDE). `PriceAdminService`, `PriceRow` i `PriceRepository` trafiają do `pricing`.
   **Dlaczego:** importy pokażą prawdziwe zależności. Test zapadki wypisze nowe naruszenia (np. `catalog uses pricing.PriceRepository`). Wpisz je do `StartTest.knownViolations` w miejsce starych wpisów o warstwach.
2. **Utwórz wejście `pricing.Pricing` i rekord `pricing.PriceQuote`.** Przenieś do `Pricing` operacje panelu cenowego i regułę promocji jako `quoteFor(sku, day)`. Przełącz katalog, a potem koszyk. Po każdym przełączeniu usuń ze stanu bazowego naprawione wpisy. Dopisz `"pricing.Pricing"` w `StartTest.moduleEntryPoints`.
   **Dlaczego:** reguła trafia do właściciela danych i istnieje w jednym miejscu.
3. **Ogranicz widoczność.** Usuń `public` z `PriceRow`, `PriceRepository`, `Product`, `ProductRepository`. Daj katalogowi i koszykowi publiczne wejścia, które same tworzą swoje wnętrze.
   **Dlaczego:** od tej chwili import tabeli cen spoza modułu się nie kompiluje. Lista dozwolonych typów zostaje dla tego, czego widoczność nie obejmie.

## Na co uważać

- **Pułapka: wejście modułu jako CRUD.** `Pricing` z metodami `findPrice/savePrice/updatePromotion`, zwracające `PriceRow`, wygląda jak moduł, ale niczego nie ukrywa. Reguła promocji i tak zostałaby w katalogu i koszyku. Łapie to `moduleEntryPointsOfferDomainOperations`, gdy dopiszesz `pricing.Pricing` do hooka.
- **Granica dnia promocji.** Promocja obowiązuje do `lastDay` **włącznie**. Zamiana `!today.isAfter(lastDay)` na `today.isBefore(lastDay)` przy przenoszeniu reguły łapią `promotionValidOnLastDay` i `cartAgreesWithPage`.
- **Model opublikowany nie jest wierszem tabeli.** Jeśli `quoteFor` zwróci `PriceRow`, katalog znowu zależy od sposobu przechowywania. Łapią to zapadka (`catalog uses pricing.PriceRow`) i test wejścia.
- **Zapadka działa w obie strony.** Naprawione naruszenie, którego nie usuniesz ze stanu bazowego, też wywraca test.

## Gotowe, gdy

- `StartTest` jest zielony, a `knownViolations` w nim jest pusty.
- `moduleEntryPoints` w `StartTest` wymienia `pricing.Pricing`.
- Reguła `isAfter(...)` występuje w kodzie dokładnie raz, w module `pricing`.
- Tylko wejścia modułów i `PriceQuote` są publiczne.

## Rozwiązanie

Rozwiązanie jest w `solution/`, a `SolutionTest` dodatkowo sprawdza, że wnętrze modułów jest pakietowe. Zwróć uwagę na trzy rzeczy:

- `Pricing.quoteFor` zwraca `Optional<PriceQuote>`. „Brak ceny” jest częścią interfejsu modułu, a nie wartością `null`.
- Tekst „promocja do …” składa katalog, bo to sprawa prezentacji. Moduł cen podaje tylko fakt: cenę i ostatni dzień promocji.
- `StoreApp` widzi tylko trzy wejścia. Kolejność tworzenia (`Pricing` przed `Catalog` i `Cart`) pokazuje kierunek zależności.
