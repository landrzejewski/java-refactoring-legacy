# Moduł 9, ćwiczenie 1. Herbaciarnia podzielona według techniki

**Techniki:** Move Class, pakiety według biznesu, API modułu (fasada i rekordy), ukrywanie wnętrza modułu · **Slajdy:** 9.2, 9.3
**Kod:** `start/` · **Test:** `mvn test -Dtest=StoreTest` (albo ⌃R w IntelliJ na klasie `StoreTest`)

## Sytuacja

Mały sklep internetowy z herbatą przyjmuje zamówienia, zdejmuje towar z magazynu, anuluje zamówienia i wystawia faktury. Działa poprawnie, ale pakiety pokazują technikę, a nie to, co robi sklep:

```
start/controller   StoreController
start/service      ProductService, OrderService, InvoiceService
start/repository   ProductRepository, OrderRepository, InvoiceRepository
start/model        Product, Order, OrderItem, Invoice
```

Wszystko jest publiczne, bo każdy pakiet potrzebuje każdego innego. Serwisy sięgają do cudzych repozytoriów i zmieniają cudze obiekty:

```java
// OrderService.placeOrder: zamówienia same zdejmują towar z magazynu
Product product = productRepository.findBySku(entry.getKey());
product.setStock(product.getStock() - entry.getValue());

// OrderService.cancelOrder: zamówienia pytają tabelę faktur
if (invoiceRepository.findByOrderId(orderId) != null) {
    return "ERROR: zamowienie zafakturowane";
}
```

Dlaczego to boli:

- `OrderService` zna trzy repozytoria, a `InvoiceService` czyta `OrderRepository` i `ProductRepository`. Zamówienia i faktury znają nawzajem swoje dane.
- Reguły magazynu (ile zostało, kiedy brakuje towaru) są w `OrderService`, a nie przy produktach. `Product.setStock` może wywołać każdy.
- `StoreController` sprawdza puste zamówienie i ilości. To reguły zamówienia, które przy drugim wejściu (import pliku, aplikacja mobilna) trzeba by powtórzyć (slajd 9.4).
- Zmiana „jak liczymy dostawę” albo „kiedy wolno anulować” dotyka pakietów `service`, `model` i `repository` naraz.

## Zadanie

Podziel `start` na trzy moduły biznesowe: `catalog` (produkty i magazyn), `ordering` (zamówienia, dostawa, anulowanie) i `invoicing` (faktury). Każdy moduł ma mieć jedną publiczną klasę wejściową z operacjami w języku dziedziny oraz publiczne rekordy tylko do odczytu. Repozytoria i encje mają być niewidoczne spoza modułu. Zachowanie sklepu się nie zmienia.

Nie zmieniaj `StoreApi` ani `OrderLine`: to kontrakt, z którego korzystają testy. Zostaw też klasę `start/StoreApplication` z metodą `create()` w pakiecie `start`, bo przez nią testy tworzą sklep. Jej wnętrze możesz dowolnie zmieniać.

## Kroki

Po każdym kroku uruchom `StoreTest`. Grupa `Start` ma być zielona.

1. **Narysuj mapę zależności.** Otwórz importy `OrderService` i `InvoiceService` i wypisz, kto sięga do czyjego repozytorium. Przypisz każdą klasę do modułu: `catalog` (`Product`, `ProductRepository`, `ProductService`), `ordering` (`Order`, `OrderItem`, `OrderRepository`, `OrderService`), `invoicing` (`Invoice`, `InvoiceRepository`, `InvoiceService`).
   **Dlaczego:** granicę wyznacza pytanie „kto jest właścicielem danych” (slajd 9.1). Mapa pokazuje dwie strzałki, które nie powinny istnieć: `OrderService` → `ProductRepository` (zamówienia zmieniają magazyn) i `OrderService` → `InvoiceRepository` (zamówienia czytają faktury), a także `InvoiceService` → `ProductRepository`.

2. **Move Class (F6) bez zmiany treści.** Utwórz pakiety `start/catalog`, `start/ordering`, `start/invoicing` i przenieś do nich klasy według mapy. `StoreController` przenieś do `start` (obok `StoreApplication`). Usuń puste pakiety `controller`, `service`, `repository`, `model`.
   **Dlaczego:** pierwszy krok ze slajdu 9.3: najpierw ruch, potem zmiana. IntelliJ poprawi importy, a test zostanie zielony, bo nic się nie zmieniło poza pakietami. Teraz importy między pakietami są importami między modułami i od razu widać, gdzie `ordering` sięga do `catalog.ProductRepository`.

3. **Rename (⇧F6) serwisów na klasy wejściowe modułów:** `ProductService` → `Catalog`, `OrderService` → `Ordering`, `InvoiceService` → `Invoicing`. Na razie `StoreApplication.create()` dalej tworzy repozytoria i przekazuje je klasom wejściowym.
   **Dlaczego:** moduł ma jedno wejście, którego nazwa mówi, co moduł robi. Nazwa `OrderService` mówi tylko, że to „jakaś usługa”. Repozytoria są jeszcze współdzielone, bo `Ordering` i `Invoicing` wciąż czytają cudze dane. Zmienimy to w krokach 4 i 5.

4. **Katalog sam pilnuje magazynu.** Dodaj do `Catalog` operacje `offer(sku)` (zwraca `Optional` z nowym publicznym rekordem `ProductOffer(sku, name, price, available)`), `take(sku, quantity)` i `putBack(sku, quantity)`. W `Product` zamień `setStock` na metody `take` i `putBack` (⌥⌘M Extract Method na `product.setStock(product.getStock() - ...)`, a potem F6 Move do `Product`). W `Ordering` zastąp każde użycie `ProductRepository` wywołaniem `Catalog`.
   **Dlaczego:** slajdy 9.2 i 9.3: proś moduł o operację, zamiast wyciągać jego dane i decydować za niego. `Ordering` przestaje wiedzieć, jak katalog przechowuje produkty. Zapamiętaj w `OrderItem` nazwę produktu z oferty: faktura nie będzie musiała pytać katalogu.

5. **Zamówienie samo zna swój status.** Dodaj do `Ordering` metody `details(orderId)` (zwraca `Optional` z publicznym rekordem `OrderDetails`: identyfikator, klient, pozycje z nazwą, ilością i ceną, dostawa, czy anulowane) oraz `markInvoiced(orderId)`. `Invoicing` czyta zamówienie tylko przez `details` i po wystawieniu faktury woła `markInvoiced`. `Ordering.cancel` sprawdza własny status (np. enum `NEW`, `INVOICED`, `CANCELLED`) zamiast `InvoiceRepository`.
   **Dlaczego:** w starcie zamówienia i faktury znają nawzajem swoje repozytoria. Reguła „zafakturowanego nie anulujesz” dotyczy zamówienia, więc dane potrzebne do jej sprawdzenia też należą do zamówienia (slajd 9.1, pytanie 3). Teraz zależność biegnie w jedną stronę: `invoicing` → `ordering` → `catalog`.

6. **Przenieś reguły z kontrolera do modułu.** Sprawdzanie pustego zamówienia i ilości przenieś z `StoreController.placeOrder` do `Ordering` (F6 Move albo wytnij i wklej na początek metody). Kontroler tylko przekazuje wywołania.
   **Dlaczego:** to reguły zamówienia, a nie obsługi żądania. Kontroler jest warstwą interfejsu i nie powinien mieć reguł biznesowych (slajd 9.4).

7. **Ukryj wnętrze modułów.** Teraz każde repozytorium jest używane tylko we własnym module, więc niech moduł tworzy je sam (pole `private final ProductRepository products = new ProductRepository();` w `Catalog` zamiast parametru konstruktora, tak samo w `Ordering` i `Invoicing`). `StoreApplication.create()` łączy już tylko klasy wejściowe: `new Ordering(catalog)`, `new Invoicing(ordering)`. Potem usuń słowo `public` z `Product`, `ProductRepository`, `Order`, `OrderItem`, `OrderRepository`, `Invoice`, `InvoiceRepository` i z ich konstruktorów i metod (IntelliJ podpowiada to inspekcją *Declaration access can be weaker*, ⌥⏎ na podświetlonej deklaracji). Jeśli kompilator zgłosi błąd, to znaczy, że ktoś spoza modułu wciąż sięga do jego wnętrza: popraw to, zamiast przywracać `public`. Na koniec odkomentuj w `StoreTest` linię `// @Nested class StartBoundaries ...` i uruchom test.
   **Dlaczego:** trzeci krok ze slajdu 9.3. Repozytorium jest szczegółem modułu, więc nikt z zewnątrz nie powinien go dostawać ani tworzyć. Granica, której nikt nie sprawdza, znika po kilku miesiącach. W Javie kompilator pilnuje widoczności, a `StoreBoundaries` sprawdza, że każdy moduł ma jedną publiczną klasę, nazwę biznesową i nie wystawia w API typów wewnętrznych.

## Gotowe, gdy

- `StoreTest` jest zielony, łącznie z odkomentowaną grupą `StartBoundaries`.
- W `start` nie ma pakietów `controller`, `service`, `repository`, `model`.
- Każdy moduł ma jedną publiczną klasę (`Catalog`, `Ordering`, `Invoicing`), a poza nią publiczne są tylko rekordy.
- Żaden moduł nie importuje cudzego repozytorium ani encji. `Invoicing` zależy tylko od `Ordering`, a `Ordering` tylko od `Catalog`.
- `StoreController` nie zawiera żadnej reguły biznesowej.

## Rozwiązanie

`solution/` z modułami `catalog`, `ordering` i `invoicing` oraz `StoreApplication` i `StoreController` w korzeniu. Zwróć uwagę, że `OrderDetails` i `ProductOffer` to rekordy z tym, czego potrzebuje odbiorca, a nie encje. Status zamówienia przeszedł z faktur do zamówień, dzięki czemu zniknęła zależność w obie strony.
