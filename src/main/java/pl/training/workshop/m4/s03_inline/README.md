# m4/s03 – Koszyk i ocena kuriera: kiedy wklejenie zmiennej i metody zmienia zachowanie

**Slajdy:** 4.3 (Wklejenie zmiennej · Skutki wklejenia zmiennej · Wklejenie metody · Ograniczenia wklejenia metody)
**Technika:** wklejenie zmiennej / Inline Variable, wklejenie metody / Inline Method (Fowler, wyd. 2: Inline Variable, Inline Function)
**Kod:** `start/CartService.java`, `start/OrderQueries.java`, `start/CourierRating.java`, `start/ExpressCourierRating.java` · kontrakt (nie zmieniaj): `CartOperations`, `SettlementQuery`, `RatingPolicy`, `Cart`, `CartLine`, `PlacedOrder`, `Courier`, `Delivery`, bezargumentowe konstruktory czterech klas
**Test:** `scripts/warsztat.sh test m4/s03` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Wklejenie zmiennej** to odwrotność jej wyodrębnienia. Stosuje się je, gdy nazwa nie mówi więcej niż wyrażenie (`boolean paid = order.isPaid(); return paid;`) albo gdy zmienna przeszkadza w kolejnej refaktoryzacji. Mechanika: sprawdź skutki uboczne wyrażenia, oznacz zmienną `final` (błąd kompilacji = więcej niż jedno przypisanie), zastępuj użycia pojedynczo, usuń deklarację.

Zmienna zapamiętuje wynik z chwili przypisania. Po wklejeniu wyrażenie liczy się przy każdym użyciu. Numer dokumentu, odczyt zegara czy zapytanie do bazy wykonają się wtedy wielokrotnie. **Zadeklarowany typ zmiennej wybiera przeciążenie:** `Integer productId = line.productId(); productIds.remove(productId)` woła `remove(Object)`, a po wklejeniu `remove(line.productId())` z argumentem `int` woła `remove(int index)`. Kod kompiluje się bez ostrzeżeń, a z listy znika inny element.

**Wklejenie metody** zastępuje wywołania treścią metody. Stosuje się je, gdy treść jest równie czytelna jak nazwa albo gdy metody podzielono źle i łatwiej skleić je i podzielić na nowo. Najpierw trzeba sprawdzić, czy metoda nie jest nadpisywana: wklejenie wersji bazowej odbiera podklasom ich wersję. Ograniczenia:

- argument użyty w treści kilka razy po wklejeniu liczy się kilka razy;
- `synchronized` i `@Transactional` należą do metody i nie przechodzą z treścią;
- metodę publiczną wkleja się tylko u klientów, których kod kontrolujemy.

Jednolinijkowa metoda, której nazwa wyraża regułę dziedziny, zostaje.

## Sytuacja

Trzy klasy, w każdej jedna rzecz kusi do wklejenia:

```java
Integer productId = line.productId();          // CartService: productId() zwraca int
cart.productIds().remove(productId);

boolean paid = order.isPaid();                  // OrderQueries.isSettled
return paid;

private boolean isLate(Delivery d) { return d.isLate(); }               // CourierRating
protected boolean tooManyLateDeliveries(int late) { return late > 5; }  // nadpisana w ExpressCourierRating (> 2)
```

Wyglądają tak samo niewinnie, a tylko jedna para jest bezpieczna bez myślenia.

## Kroki

0. **Przeczytaj `InlineContractTest`.** Koszyk `[5, 2, 7]` jest dobrany tak, że indeks 2 i produkt 2 to różne elementy. Kurier z trzema spóźnieniami rozróżnia próg bazowy (> 5) od ekspresowego (> 2).
1. **Wklej `paid` (`step1`).** Kursor na `paid`, ⌥⌘N.
   **Dlaczego:** nazwa nic nie dodaje, wyrażenie nie ma skutków ubocznych i jest użyte raz. Metoda `isSettled` **zostaje**, choć ma jedną linię: nazywa regułę „zamówienie rozliczone”.
2. **Wklej prywatne `isLate` (`step2`).** ⌥⌘N na deklaracji metody, „Inline all and remove the method”.
   **Dlaczego:** metoda prywatna nie może być nadpisana, a jej treść `delivery.isLate()` mówi to samo co nazwa. Reguła „spóźnione” ma już nazwę w `Delivery.isLate()`. **Nie wklejamy `tooManyLateDeliveries`:** ⌥F7 albo ikona w marginesie pokazuje nadpisanie w `ExpressCourierRating`.
3. **Wklej `productId` z zachowaniem typu (`step3`).** Wynik: `cart.productIds().remove(Integer.valueOf(line.productId()))`. Po wklejeniu w IDE sprawdź, czy IDE samo dodało rzutowanie. Przy ręcznym wklejeniu zrób to sam.
   **Dlaczego:** zmienna typu `Integer` wybierała `remove(Object)`. `Integer.valueOf` zachowuje ten wybór jawnie i widać go w kodzie, a nie tylko w typie zmiennej, która znika.

## Na co uważać

- **`remove(int)` zamiast `remove(Object)`.** Wklejenie `remove(line.productId())` usuwa z `[5, 2, 7]` element o indeksie 2, a zostaje `[5, 2]`. Łapią to `removesProductByIdNotByIndex`, `removesFirstOccurrenceOnly` i `missingProductLeavesCartUntouched` (próba: `[5, 2]`, `[2, 5]` i `[5]`).
- **Wklejenie metody nadpisywanej.** Treść bazowa `lateDeliveries > 5` wklejona do `rating` sprawia, że `ExpressCourierRating` przestaje mieć własny próg. Łapie to `expressCourierUsesOverriddenThreshold` (próba: ocena 1 zamiast 2).
- **Wklejenie wyrażenia ze skutkiem.** Tu go nie ma, ale gdyby `paid` przechowywało `paymentGateway.checkStatus(order)`, wklejenie przy dwóch użyciach wykonałoby dwa zapytania (slajd „Skutki wklejenia zmiennej”; tę pułapkę łapie test `quoteNumberIsDrawnOnce` w scenie m4/s02).
- **Metoda z nazwą reguły.** Wklejenie `isSettled` do klientów usunęłoby jedyne miejsce, w którym reguła ma nazwę.

## Testy

`InlineContractTest` (abstrakcyjny, 10 testów w trzech grupach `@Nested`) przechodzi dla `start` i każdego kroku:

- koszyk: usunięcie wartości, a nie indeksu; tylko pierwsze wystąpienie; brak produktu;
- rozliczenie: pełna wpłata i niedopłata;
- ocena: progi kuriera standardowego i ekspresowego, doręczenie punktualne.

Podklasy tworzą cztery klasy wariantu. Ocenę ekspresową test woła przez interfejs `RatingPolicy`, czyli tak, jak robi to każdy klient.

## Efekt

W kodzie nie ma już pośredników, które niczego nie mówiły. Zostały nazwy, które coś znaczą: `isSettled`, `Delivery.isLate`, `tooManyLateDeliveries`. Wybór przeciążenia `remove` jest widoczny w kodzie, a nie ukryty w typie zmiennej.

## Pytanie kontrolne

Kiedy wklejenie zmiennej zmienia zachowanie programu? (Pytania kontrolne części 4–6, pytanie 1.)
