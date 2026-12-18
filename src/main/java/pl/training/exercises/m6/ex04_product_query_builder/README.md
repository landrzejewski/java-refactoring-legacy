# m6/ex04 – Zapytanie katalogu z dziewięcioma parametrami i kolumną nulli

**Do sceny:** m6/s04 · **Slajdy:** 6.4 (Wzorzec Budowniczy: odmiana Blocha; Moment sprawdzania danych i koszty Budowniczego)
**Technika:** Budowniczy Blocha zamiast konstruktora teleskopowego; ta sama zasada co Encapsulate Composite with Builder: klient opisuje, z czego składa się wynik
**Kod:** `start/ProductSearchQuery.java`, `start/CatalogController.java` · kontrakt (nie zmieniaj): `CatalogQueries`, konstruktor `CatalogController()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex04_product_query_builder.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Katalog pyta wyszukiwarkę produktów przez `ProductSearchQuery`. Konstruktor ma dziewięć parametrów, z których prawie wszystkie są opcjonalne, więc klient wygląda tak:

```java
new ProductSearchQuery(null, category, null, null, null, true, page, 48, "price_asc")
```

Nikt nie wie bez zaglądania do konstruktora, który `null` jest którym parametrem. Dwa sąsiednie `BigDecimal` (`minPrice`, `maxPrice`) można zamienić miejscami bez błędu kompilacji. Zespół wyszukiwarki dodaje teraz dziesiąty parametr (ocena klientów od N gwiazdek), a każde wywołanie konstruktora trzeba będzie poprawić.

## Zadanie

Zastąp publiczny konstruktor budowniczym Blocha: `ProductSearchQuery.builder().category(...).inStockOnly().page(2).build()`. Konstruktor zapytania ma być prywatny.

Nie zmieniaj:

- wyników zapytań, w tym wartości domyślnych;
- wyjątku dla odwróconych granic ceny;
- konstruktora `CatalogController()`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Spisz wartości domyślne.** W start `null` dla strony daje 0, dla rozmiaru 20, dla sortowania `relevance`, a dla marek pustą listę.
   **Dlaczego:** w budowniczym te wartości staną się początkowymi wartościami pól. Pole `int` bez inicjalizacji ma 0, a nie 20.
2. **Dodaj zagnieżdżoną klasę `Builder` z metodą `build()`, która woła istniejący konstruktor.** Na razie nikt jej nie używa.
   **Dlaczego:** najmniejszy element wzorca, który wywołuje stary kod.
3. **Przełączaj klientów w `CatalogController` po jednym** i uruchamiaj testy po każdym.
   **Dlaczego:** jedno przełączenie to jeden przebieg testów.
4. **Zmień konstruktor zapytania na prywatny, przyjmujący budowniczego.** Listę marek skopiuj (`List.copyOf`). Regułę `minPrice > maxPrice` zostaw w konstruktorze, czyli w `build()`.
   **Dlaczego:** gdy nikt spoza klasy nie tworzy zapytań, konstruktor może zniknąć z interfejsu.

## Na co uważać

- **Wartości domyślne.** Budowniczy z `private int size;` zamiast `= 20` zmienia każde zapytanie. Łapie to `quickSearchUsesDefaults`.
- **Moment sprawdzania danych.** Reguła `minPrice > maxPrice` dotyczy dwóch pól. Sprawdzana w `minPrice(...)` nie zadziała, gdy klient poda dolną granicę przed górną. Sprawdzana w `maxPrice(...)` zależy od kolejności wywołań. Miejscem dla takiej reguły jest `build()`. Komunikat też należy do kontraktu. Sprawdzanie w `minPrice(...)` i inny komunikat łapie `invertedPriceRangeIsRejected`. Sprawdzania w `maxPrice(...)` ten test nie wykryje, jeśli kontroler ustawia dolną granicę przed górną (jak w rozwiązaniu).
- **Budowniczy nie współdzieli kolekcji z produktem.** `brandFacets` wywołuje `build()` kilka razy na jednym budowniczym. Jeśli zapytanie dostanie listę marek budowniczego, a nie jej kopię, wszystkie zapytania pokażą wszystkie marki. Łapie to `brandFacetsDoNotShareBrands`.
- **Budowniczy nie jest potrzebny wszędzie.** Dla obiektu z kilkoma wymaganymi polami konstruktor albo rekord jest lepszy, bo kompilator pilnuje, że podano wszystko. Budowniczy takiej gwarancji nie daje.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `ProductSearchQuery` nie ma publicznego konstruktora, a w `CatalogController` nie ma ani jednego `null`.
- Wartości domyślne są zapisane w jednym miejscu: w polach budowniczego.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na trzy rzeczy:

- Konstruktor zapytania przyjmuje budowniczego i kopiuje z niego pola. Lista marek to `List.copyOf`.
- `inStockOnly()` nie ma parametru. Flaga logiczna jako argument byłaby tym samym problemem co `true` w konstruktorze (slajd 7.11).
- `brandFacets` celowo używa jednego budowniczego wielokrotnie, bo tak wygląda prawdziwe użycie przy filtrach z zaznaczaniem.
