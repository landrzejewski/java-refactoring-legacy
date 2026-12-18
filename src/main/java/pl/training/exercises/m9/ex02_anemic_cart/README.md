# m9/ex02 – Koszyk, do którego lista życzeń dokłada sztuki z pominięciem limitu

**Do sceny:** m9/s02 · **Slajdy:** 9.2 (Odpowiedzialność metody i klasy · Model anemiczny)
**Technika:** Move Method, Encapsulate Collection (Fowler); Information Expert, Tell, Don't Ask
**Kod:** `start/Cart.java`, `start/CartService.java`, `start/WishlistService.java` · kontrakt (nie zmieniaj): `CartDesk`, bezparametrowy konstruktor `CartDeskApp()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex02_anemic_cart.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Regulamin sklepu: w koszyku może być najwyżej 10 sztuk jednego produktu (ochrona przed wykupywaniem promocji przez hurtowników). Regułę zna tylko `CartService`, czyli przycisk „Dodaj do koszyka” na stronie produktu.

`Cart` ma tylko gettery, a `getItems()` oddaje wewnętrzną listę. `WishlistService` („Przenieś do koszyka” z listy życzeń) robi po prostu:

```java
cart.getItems().add(new CartItem(sku, quantity));
```

Skutek: z listy życzeń da się włożyć 13 sztuk produktu, a ten sam produkt pojawia się w koszyku w dwóch pozycjach. Dział promocji chce wprowadzić osobny limit dla produktów w promocji. Dziś trzeba by go dopisać w każdym miejscu, które zmienia koszyk, a jedno z tych miejsc nie sprawdza nawet obecnego limitu.

## Zadanie

Przenieś regułę do koszyka: `cart.add(sku, quantity)` sprawdza limit, łączy pozycje tego samego produktu i zmienia stan dopiero po sprawdzeniu. Wszystkie wejścia wołają `cart.add`. `getItems()` zwraca widok tylko do odczytu.

Przełączenie listy życzeń i zamknięcie kolekcji to **świadome zmiany zachowania**, a nie refaktoryzacja. Każda to osobny commit i zmiana hooka w `StartTest` (`wishlistEnforcesRules()`, `itemsAreReadOnly()`).

## Kroki

1. **Move Method: `Cart.add(sku, quantity)`** z ciałem `CartService.addFromProductPage`. `CartService` tylko deleguje. Uruchom testy: zachowanie się nie zmienia.
   **Dlaczego:** Information Expert. Koszyk ma pozycje, więc on wie, ile sztuk produktu już zawiera.
2. **Przełącz `WishlistService` na `cart.add`.** W `StartTest` nadpisz `wishlistEnforcesRules()` tak, żeby zwracało `true`. Uruchom testy.
   **Dlaczego:** to zmiana zachowania dla klientów listy życzeń. Osobny commit pozwala ją osobno przejrzeć i zaakceptować (albo wycofać).
3. **Encapsulate Collection:** `getItems()` zwraca `Collections.unmodifiableList(items)`, a `setQuantity` w `CartItem` przestaje być publiczne. Nadpisz `itemsAreReadOnly()` w `StartTest`.
   **Dlaczego:** dopóki lista jest otwarta, każde nowe wejście może ominąć regułę tak samo jak lista życzeń.

## Na co uważać

- **Limit dotyczy sumy sztuk, nie jednego dodania.** Naiwne przeniesienie sprawdza `quantity > 10` zamiast `istniejące + quantity > 10`. 6 + 5 sztuk przejdzie. Wykrywa to test `limitAppliesToTotalNotSingleAdd`.
- **Limit włącznie.** 4 + 6 = 10 sztuk jest dozwolone (test `tenUnitsAreAllowed`). Zamiana `>` na `>=` przy przepisywaniu warunku go złamie.
- **Najpierw sprawdzenia, potem zmiana.** Odrzucone dodanie nie może zmienić ilości ani dodać pustej pozycji (testy `limitAppliesToTotalNotSingleAdd`, `elevenAtOnceIsRejected`).
- **Łączenie pozycji to też reguła.** Jeśli `Cart.add` tylko dopisuje pozycję, a łączenie zostanie w `CartService`, lista życzeń dalej będzie tworzyć duplikaty (test `wishlistAndExistingProduct`).
- **Widok zamiast kopii.** `List.copyOf(items)` też nie pozwala dodawać, ale nie pokazuje późniejszych zmian. Kod, który trzyma referencję do listy pozycji (np. widok koszyka), przestałby się odświeżać.

## Gotowe, gdy

- `StartTest` z hookami `wishlistEnforcesRules()` i `itemsAreReadOnly()` ustawionymi na `true` jest zielony.
- `CartService` i `WishlistService` nie zawierają żadnego warunku, tylko `cart.add(...)`.
- Nikt poza pakietem koszyka nie może zmienić liczby sztuk w pozycji.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`, a `SolutionTest` nadpisuje oba hooki. Zwróć uwagę na dwie rzeczy:

- Stała `MAX_UNITS_PER_PRODUCT` jest w `Cart`, a nie w usługach. Osobny limit dla promocji będzie zmianą jednej klasy.
- Konstruktor i `setQuantity` w `CartItem` są pakietowe: pozycje tworzy i zmienia wyłącznie koszyk.
