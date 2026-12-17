# Moduł 9, ćwiczenie 2. Zamówienie hurtowe, które każdy może popsuć

**Techniki:** Move Method, Encapsulate Collection, Remove Setting Method, Introduce Value Object, Replace Error Code with Exception, agregat i jego korzeń · **Slajdy:** 9.4, 9.7
**Kod:** `start/` · **Test:** `mvn test -Dtest=PurchaseOrderTest` (albo ⌃R w IntelliJ na klasie `PurchaseOrderTest`)

## Sytuacja

Hurtownia materiałów biurowych przyjmuje zamówienia od firm. Zamówienie (`PurchaseOrder`) ma pozycje, sumę i status. Obowiązują reguły:

- najwyżej 5 pozycji, ilość w pozycji od 1 do 100, cena dodatnia;
- ten sam produkt nie może mieć dwóch cen, a ponowne dodanie produktu zwiększa ilość;
- suma jest zawsze sumą wartości pozycji;
- zatwierdzić można zamówienie niepuste o wartości co najmniej 50.00, a zatwierdzonego nie wolno już zmieniać.

`PurchaseOrder` i `OrderLine` mają tylko gettery i settery. Wszystkich reguł pilnuje `PurchaseOrderService` i robi to ręcznie w każdej metodzie:

```java
// PurchaseOrderService.addItem
line.setQuantity(line.getQuantity() + quantity);
order.setTotal(order.getTotal().add(unitPrice.multiply(BigDecimal.valueOf(quantity))));

// PurchaseOrderService.removeItem
order.getLines().remove(line);
order.setTotal(order.getTotal().subtract(line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()))));
```

Dlaczego to boli:

- Suma jest przechowywana w polu `total` i poprawiana w trzech miejscach, za każdym razem inaczej (dodanie, różnica, odjęcie). Nowa operacja, która o tym zapomni, zostawi złą sumę.
- `getLines()` zwraca prawdziwą listę, więc `order.getLines().add(...)` z dowolnego miejsca dodaje szóstą pozycję, pomija limit i nie zmienia sumy.
- `setStatus("DRAFT")` odmraża zatwierdzone zamówienie, a `setTotal(...)` ustawia dowolną sumę. Reguły obowiązują tylko wtedy, gdy ktoś przejdzie przez serwis.
- Sprawdzenie `quantity < 1 || quantity > 100` jest powtórzone w `addItem` i `changeQuantity`, a jeszcze raz w innej postaci przy łączeniu ilości.

To jest anemiczny model (slajd 9.4): klasa domeny istnieje tylko z nazwy, a serwis rośnie z każdą regułą.

## Zadanie

Zrób z `PurchaseOrder` agregat: korzeń, który sam pilnuje swoich reguł, tak że nie da się ich złamać z zewnątrz. Zamiast setterów mają być operacje biznesowe (`add`, `changeQuantity`, `remove`, `confirm`), suma ma wynikać z pozycji, a ilość i cena mają być obiektami wartości. `PurchaseOrderService` ma tylko znaleźć zamówienie, poprosić je o operację i przetłumaczyć odmowę na odpowiedź.

Nie zmieniaj `OrderDesk`: to kontrakt, z którego korzystają testy. Zostaw klasę `start/PurchaseOrderService` (testy tworzą ją przez `new`). Teksty odpowiedzi, w tym komunikaty błędów, mają zostać identyczne.

Testy kontraktu (`PurchaseOrderContract`) sprawdzają zachowanie przez `OrderDesk`, więc przechodzą zarówno na starcie, jak i na rozwiązaniu. Grupa `Solution` w `PurchaseOrderTest` ma dodatkowe testy niezmienników: próbują złamać agregat z pominięciem serwisu (wyczyścić listę pozycji, dodać szóstą pozycję, zmienić zatwierdzone zamówienie). Takie testy dotyczą tylko rozwiązania, bo w kodzie startowym nie da się niczego zablokować: każdy może wywołać `setTotal`. Jeśli chcesz sprawdzić tak samo swój agregat, skopiuj te testy i dopasuj nazwy klas.

## Kroki

Po każdym kroku uruchom `PurchaseOrderTest`. Grupa `Start` ma być zielona.

1. **Extract Method (⌥⌘M) i Move Method (F6): operacje do korzenia.** W `PurchaseOrderService.addItem` zaznacz fragment od sprawdzenia statusu do końca metody i wyodrębnij go jako metodę z parametrami `order, sku, quantity, unitPrice`. Przenieś ją do `PurchaseOrder` (F6 Move; jeśli IntelliJ zrobił metodę statyczną, użyj ⌃T → *Convert to Instance Method* i wybierz parametr `order`) i nazwij `add`. Na razie może zwracać `String` (`"OK"` albo `"ERROR: ..."`). Tak samo zrób `changeQuantity`, `remove` i `confirm`. Sprawdzanie ilości i ceny na początku `addItem` i `changeQuantity` na razie zostaw w serwisie.
   **Dlaczego:** reguła dotycząca jednego obiektu należy do tego obiektu (slajd 9.4). Gdy reguły zamówienia są w zamówieniu, nikt nie musi ich powtarzać w kolejnym serwisie. Zostawiamy jeszcze tekstowe kody błędów, żeby ten krok był samym przeniesieniem kodu.

2. **Suma liczona z pozycji.** Zastąp pole `total` metodą `total()`, która sumuje `unitPrice × quantity` wszystkich pozycji. Usuń `setTotal` (⌘⌦ Safe Delete) razem ze wszystkimi wywołaniami.
   **Dlaczego:** najpewniejszy niezmiennik to taki, którego nie trzeba pilnować. Suma liczona z pozycji nie może się z nimi rozjechać, a znikają trzy ręczne poprawki sumy w `add`, `changeQuantity` i `remove`.

3. **Encapsulate Collection i Remove Setting Method.** Niech `lines()` zwraca kopię tylko do odczytu (`List.copyOf(...)`), a pozycje zmieniają się tylko przez operacje korzenia. Usuń `setLines`, `setStatus`, `setId` i `setCustomer`: numer i klienta przekaż w konstruktorze, a status zmieniaj tylko w `confirm`. Zamień status `String` na enum `OrderStatus` z etykietą (`SZKIC`, `ZATWIERDZONE`) i zrób z `OrderLine` niezmienny rekord: zmiana ilości tworzy nową pozycję, którą korzeń podmienia u siebie.
   **Dlaczego:** agregat jest zmieniany tylko przez korzeń (slajd 9.7). Dopóki ktoś może zmienić listę albo status z pominięciem `PurchaseOrder`, reguły z kroku 1 są tylko dobrą radą. Pozycje trzymane w `LinkedHashMap` po kodzie produktu ułatwiają szukanie i zachowują kolejność.

4. **Introduce Value Object: `Quantity` i `Money`.** `Quantity` to rekord z jedną liczbą, który w konstruktorze odrzuca wartość spoza 1-100 i ma metodę `plus`. `Money` to rekord z `BigDecimal` zaokrąglonym do groszy, z metodami `plus`, `times(Quantity)` i porównaniami. Użyj ich w `OrderLine` i w sygnaturach operacji korzenia. Sprawdzanie ilości przenieś z serwisu do `Quantity`, a sprawdzenie ceny do `OrderLine` i `PurchaseOrder.add`.
   **Dlaczego:** obiekt wartości jest niezmienny i liczy się w nim zawartość (slajd 9.7). Niepoprawnej ilości nie da się nawet utworzyć, więc trzy powtórzone warunki `quantity < 1 || quantity > 100` zamieniają się w jeden. `Money` porównuje kwoty po wartości: `21.9` i `21.90` to ta sama cena.

5. **Replace Error Code with Exception.** Operacje korzenia i konstruktory obiektów wartości zamiast zwracać `"ERROR: ..."` rzucają `OrderRejected` z komunikatem (np. `"limit 5 pozycji"`). `PurchaseOrderService` łapie ten wyjątek w jednym miejscu i zwraca `"ERROR: " + komunikat`.
   **Dlaczego:** operacja agregatu albo się udaje w całości, albo nic nie zmienia. Wyjątek przerywa ją przed jakąkolwiek zmianą i nie da się go przeoczyć tak jak zwracanego tekstu. Tłumaczenie na odpowiedź dla klienta należy do warstwy aplikacji, a nie do domeny.

6. **Odchudź serwis.** Sprawdź, że w `PurchaseOrderService` nie ma już żadnego `if` z regułą biznesową, a jedynie: znajdź zamówienie, wywołaj operację, przetłumacz odmowę, zbuduj opis w `summary`.
   **Dlaczego:** warstwa aplikacji prowadzi przypadek użycia, a nie oblicza ani nie sprawdza reguł (slajd 9.4). Nowy kanał (import z pliku, API dla partnerów) dostanie wszystkie reguły za darmo, bo są w agregacie.

## Gotowe, gdy

- `PurchaseOrderTest` jest zielony (grupy `Start` i `Solution`).
- `PurchaseOrder` i `OrderLine` nie mają żadnego publicznego settera, a `lines()` zwraca listę tylko do odczytu.
- W `PurchaseOrder` nie ma pola z sumą: `total()` liczy ją z pozycji.
- Ilość i cena są typami `Quantity` i `Money`, a warunek zakresu ilości występuje w kodzie raz.
- `PurchaseOrderService` nie zawiera żadnej reguły biznesowej i łapie `OrderRejected` w jednym miejscu.

## Rozwiązanie

`solution/PurchaseOrder.java` (korzeń), `OrderLine.java`, `Money.java`, `Quantity.java`, `OrderStatus.java`, `OrderRejected.java` i cienki `PurchaseOrderService.java`. Zwróć uwagę, że `PurchaseOrder.add` najpierw sprawdza wszystko, a dopiero potem zmienia mapę pozycji, więc odrzucona operacja niczego nie psuje. Testy niezmienników są w grupie `Solution` w `PurchaseOrderTest`.
