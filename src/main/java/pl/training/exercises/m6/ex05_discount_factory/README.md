# m6/ex05 – Rabaty tworzone konstruktorami z flagą i regułą zapisaną dwa razy

**Do sceny:** m6/s05 · **Slajdy:** 6.5 (Metody tworzące i Fabryka · Ukrycie klas za Fabryką · Granice stosowania Fabryki)
**Technika:** Replace Constructors with Creation Methods, Encapsulate Classes with Factory (Kerievsky)
**Kod:** `start/discount/*.java`, `start/CartService.java`, `start/OfferService.java` · kontrakt (nie zmieniaj): `Pricing`, `Customer`, konstruktor `PricingModule()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex05_discount_factory.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Rabaty w sklepie są dwojakie:

- **kupony.** `new Discount(10, true)` to 10%, a `new Discount(15, false)` to 15 zł. Bez zaglądania do konstruktora nie wiadomo, co znaczy `true`;
- **rabat stałego klienta.** Koszyk i oferta same wybierają `new LoyaltyDiscount(...)` albo `new NoDiscount()`. Reguła „od 10 zamówień” jest zapisana w obu miejscach, a obie klasy konkretne są publiczne (Indecent Exposure).

Marketing chce rabatu „klient firmowy: 7%”. Dziś trzeba dopisać trzecią gałąź w dwóch klasach i mieć nadzieję, że obie reguły zostaną zgodne.

## Zadanie

1. Zastąp konstruktor `Discount` metodami tworzącymi `Discount.percentage(int)` i `Discount.fixed(int)`, a konstruktor zrób prywatnym.
2. Ukryj `LoyaltyDiscount` i `NoDiscount` za fabryką `Discounts.forCustomer(customer)` w pakiecie `discount`. Klasy konkretne mają być widoczne tylko w tym pakiecie.

Nie zmieniaj cen, kolejności rabatów (najpierw kupon, potem stały klient), komunikatów błędów ani konstruktora `PricingModule()`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Dodaj metody tworzące `percentage` i `fixed`, które wołają istniejący konstruktor.** Przełącz na nie `CartService`, a potem zmień konstruktor na prywatny.
   **Dlaczego:** nazwa mówi, jaki rabat powstaje (Replace Constructors with Creation Methods). Prywatny konstruktor sprawia, że `new Discount(10, true)` przestaje się kompilować.
2. **Utwórz `Discounts.forCustomer(customer)`, która na razie tworzy rabat stałego klienta.** Przełącz na nią `CartService`.
   **Dlaczego:** slajd „Ukrycie klas za Fabryką”, punkt 1: metoda tworząca dla pierwszej klasy i przełączenie klientów.
3. **Przenieś do fabryki regułę wyboru** (`>= 10`) razem z `NoDiscount` i przełącz `OfferService`.
   **Dlaczego:** reguła jest teraz zapisana raz. Druga kopia w ofercie znika.
4. **Ogranicz widoczność `LoyaltyDiscount` i `NoDiscount` do pakietu,** gdy nikt spoza pakietu ich nie używa. Możesz zamienić je na rekordy.
   **Dlaczego:** nowy rodzaj rabatu klienta zmienia odtąd tylko pakiet `discount`.

## Na co uważać

- **Znaczenie flagi w nazwie metody.** `percentage(10)` musi tworzyć rabat procentowy, czyli `new Discount(10, true)`. Pomyłka w jednym `boolean` zmienia 10% w 10 zł. Łapie to `couponsKeepTheirMeaning`.
- **Granica reguły przy przenoszeniu do fabryki.** Reguła mówi „od 10 zamówień”. Fabryka z `> 10` odbierze rabat klientom z dokładnie dziesięcioma zamówieniami. Łapie to `loyaltyStartsAtTenOrders`.
- **Kolejność rabatów należy do zachowania.** Kupon kwotowy przed procentowym rabatem klienta daje inną kwotę niż w odwrotnej kolejności (`couponBeforeLoyalty`).
- **Ukryci twórcy.** Zanim zawęzisz widoczność, sprawdź, czy klas nie tworzy refleksja, kontener DI albo mapper. Tu ich nie ma, ale w projekcie to częsty powód, dla którego klasa „nieużywana” jednak jest używana.
- **Fabryka to nie lokalizator usług.** `Discounts` tworzy rabaty i nic więcej. Nie dodawaj do niej metody zwracającej dowolny obiekt po nazwie.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone. `SolutionTest` sprawdza też strukturę: klienci nie znają klas konkretnych ani konstruktora `Discount`.
- Reguła „od 10 zamówień” jest zapisana w jednym miejscu.
- `LoyaltyDiscount` i `NoDiscount` nie są publiczne.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na trzy rzeczy:

- `Discounts` jest jedynym publicznym punktem tworzenia rabatów klienta, a `CustomerDiscount` jedynym typem, który znają klienci.
- `LoyaltyDiscount.forOrders(...)` to metoda tworząca wewnątrz pakietu: przelicza liczbę zamówień na procent, a rekord przechowuje już sam procent.
- Gdyby fabryka wołała zawsze jeden konstruktor bez żadnej reguły, byłaby zbędną warstwą do wklejenia (slajd „Granice stosowania Fabryki”). Tu ma regułę wyboru, więc zostaje.
