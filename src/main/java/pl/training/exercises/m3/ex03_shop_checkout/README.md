# Moduł 3, ćwiczenie 3. Kontroler, który robił wszystko

**Techniki:** DIP, porty i adaptery, czysta architektura, korzeń kompozycji, Extract Method, Extract Delegate, Extract Interface, Move · **Slajdy:** 3.2, 3.4
**Kod:** `start/CheckoutController.java`, `start/ShopApplication.java` · **Test:** `mvn test -Dtest=CheckoutTest` (albo ⌃R w IntelliJ na klasie `CheckoutTest`)

## Sytuacja

`CheckoutController.handle` przyjmuje zamówienie w sklepie internetowym. Dostaje parametry żądania jako `Map<String, String>` i w jednej metodzie:

- sprawdza email i parsuje koszyk z napisu `"K-01:2,P-02:1"`;
- czyta produkty z `Database` i wyciąga cenę z wiersza przez `(BigDecimal) row[2]`;
- liczy rabat 10% od 300.00 i darmową dostawę od 150.00;
- nadaje numer, zapisuje wiersz do tabeli `orders` i wysyła mail przez `MailServer`;
- składa odpowiedź `"201 ZAM-1 124.69"`.

```java
BigDecimal discount = new BigDecimal("0.00");
if (subtotal.compareTo(new BigDecimal("300.00")) >= 0) {
    discount = subtotal.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
}
...
db.insert("orders", number, email, count, total);
mail.send("sklep@example.com", email, "Potwierdzenie zamowienia " + number, ...);
```

Reguły rabatu nie da się sprawdzić bez bazy, poczty i mapy parametrów. Kolumny tabel znają kontroler i każdy, kto kiedyś skopiuje ten kod. Gdy sklep przejdzie z maila na SMS albo z tej bazy na inną, trzeba będzie grzebać w metodzie, w której siedzi też rabat.

`Database` i `MailServer` imitują bibliotekę zewnętrzną (sterownik SQL i klienta SMTP). Należą do kontraktu i ich nie zmieniasz. `ShopApplication.checkout(Database, MailServer)` to korzeń kompozycji: przez niego testy tworzą endpoint.

## Zadanie

Wydziel przypadek użycia „złóż zamówienie” z danymi na granicy w postaci prostych rekordów, regułami cen w domenie oraz portami dla produktów, zapisu i powiadomienia. Importy mają biec do środka: domena i przypadek użycia nie znają `Database`, `MailServer` ani mapy parametrów. Wszystko łączy `ShopApplication.checkout`. Nie zmieniaj sygnatury tej metody ani typów `CheckoutEndpoint`, `Database`, `MailServer`. Konstruktory pozostałych klas możesz zmieniać dowolnie.

## Kroki

Po każdym kroku uruchom `CheckoutTest`. Grupa `Start` ma być zielona.

1. **Oddziel parsowanie żądania od reszty.** Wprowadź rekord `PlaceOrderCommand(String email, List<Item> items)` z zagnieżdżonym `Item(String sku, int quantity)` i niech pierwsza pętla wypełnia listę `Item` zamiast dwóch równoległych list `skus` i `quantities`. Instrukcję `return "404 Brak produktu ..."` zamień na rzucenie wyjątku `UnknownProductException(sku)`, który `handle` łapie i zamienia na tę samą odpowiedź.
   **Dlaczego:** przez granicę mają przechodzić proste rekordy, a nie `Map<String, String>`. Wyjątek zamiast `return` w środku pętli jest potrzebny, żeby w następnym kroku dało się wyodrębnić metodę: jej wynikiem będzie przyjęte zamówienie, a nie tekst odpowiedzi HTTP. Sprawdzanie formatu (email, pusty koszyk, ilość) zostaje w kontrolerze i odbywa się dla całego koszyka przed szukaniem produktów. Pilnuje tego test `X-99:1,K-01:0`.

2. **Extract Method (⌥⌘M), a potem nowa klasa `PlaceOrder`.** Wyodrębnij wszystko po zbudowaniu komendy do metody `PlacedOrder place(PlaceOrderCommand command)`, gdzie `PlacedOrder` to rekord z numerem, emailem i kwotami. Następnie przenieś ją do nowej klasy `PlaceOrder` (Extract Delegate: ⌃T → Delegate albo F6 Move), która na razie dostaje `Database` i `MailServer` przez konstruktor. Kontroler tylko parsuje, woła `place` i składa odpowiedź `"201 ..."`.
   **Dlaczego:** przypadek użycia to jeden cel użytkownika i kolejność kroków: znajdź produkty, policz, zapisz, powiadom. Po tym kroku kontroler jest adapterem wejściowym. Przypadek użycia wciąż importuje technikę, ale już jest w jednym miejscu.

3. **Wydziel domenę.** Utwórz rekordy `Product(sku, name, price)`, `OrderLine(product, quantity)` z metodą `value()` i `Order(List<OrderLine>)` z metodami `subtotal()`, `discount()`, `shipping()`, `total()`, `itemCount()`. Przenieś do `Order` reguły rabatu i dostawy, a liczby zamień na stałe (⌥⌘C): `DISCOUNT_MIN_SUBTOTAL`, `DISCOUNT_RATE`, `FREE_SHIPPING_MIN_SUBTOTAL`, `SHIPPING_FEE`.
   **Dlaczego:** reguła cenowa to wiedza o zamówieniu, a nie o HTTP czy bazie. W `Order` da się ją sprawdzić jednym `new Order(...)`. Testy pilnują granic: `299.99` bez rabatu, `300.00` z rabatem, `149.99` z płatną dostawą, `150.00` z darmową, i zaokrąglenia rabatu w górę (`30.005` → `30.01`).

4. **Wprowadź porty w języku przypadku użycia.** W `PlaceOrder` wyodrębnij (⌥⌘M) trzy operacje na technice: znalezienie produktu, zapis zamówienia i wysłanie potwierdzenia. Przenieś każdą do osobnej klasy adaptera (`DatabaseProductCatalog`, `DatabaseOrderStore`, `MailCustomerNotifier`), a potem wyodrębnij z nich interfejsy (⌃T → Extract Interface): `ProductCatalog.find(sku)`, `OrderStore.save(email, order)`, `CustomerNotifier.orderPlaced(placed)`. `PlaceOrder` dostaje w konstruktorze interfejsy, nie adaptery.
   **Dlaczego:** samo przekazanie `Database` przez konstruktor niczego nie odwraca, bo import zostaje ten sam. Odwrócenie następuje, gdy przypadek użycia definiuje port swoim językiem („znajdź produkt”, „zapisz zamówienie”), a adapter go implementuje. Wtedy tylko adaptery znają kolumny `row[2]`, numer `ZAM-` i treść maila. Zmiana poczty na SMS to nowy adapter, a `PlaceOrder` i `Order` zostają bez zmian.

5. **Rozłóż klasy na pakiety i sprawdź kierunek importów.** Przenieś klasy (F6 Move) do `domain` (`Product`, `OrderLine`, `Order`), `app` (`PlaceOrder`, `PlaceOrderCommand`, `PlacedOrder`, porty) i `adapter` (kontroler i trzy adaptery wyjściowe). Przejrzyj sekcje `import` w każdym pliku.
   **Dlaczego:** cztery foldery o dobrych nazwach nie tworzą architektury. Liczy się kierunek importów: `adapter` importuje `app` i `domain`, `app` importuje tylko `domain`, a `domain` nie importuje niczego z tego ćwiczenia. Porty leżą w `app`, czyli po stronie, która z nich korzysta.

6. **Złóż całość w korzeniu kompozycji.** `ShopApplication.checkout(database, mailServer)` tworzy adaptery, `PlaceOrder` i kontroler, i zwraca kontroler. Sygnatura metody zostaje bez zmian.
   **Dlaczego:** jedno miejsce zna wszystkie klasy i decyduje, co z czym połączyć. Reszta dostaje zależności przez konstruktor. Dlatego testy przeżyły wszystkie zmiany konstruktorów: wchodzą tylko przez `checkout`. Policz też koszt: zamiast dwóch klas jest kilkanaście typów. Tu się to opłaca, bo są dwa prawdziwe skutki zewnętrzne i reguła cenowa, która będzie się zmieniać.

## Gotowe, gdy

- `CheckoutTest` jest zielony (grupy `Start` i `Solution`).
- Klasy z `domain` i `app` nie importują `Database`, `MailServer`, `CheckoutEndpoint` ani `java.util.Map`.
- Reguły rabatu i dostawy są w jednej klasie domeny i mają nazwane stałe.
- Indeksy kolumn (`row[1]`, `row[2]`) i nazwy tabel występują tylko w adapterach bazy, a treść maila tylko w adapterze poczty.
- Obiekty tworzy tylko `ShopApplication.checkout`.

## Rozwiązanie

`solution/ShopApplication.java` oraz pakiety `solution/domain`, `solution/app` i `solution/adapter`. Zwróć uwagę, że walidacja formatu żądania została w kontrolerze, a przypadek użycia dostaje już poprawną komendę.
