# m9/ex01 – Próg darmowej dostawy liczony w module zamówień

**Do sceny:** m9/s01 · **Slajdy:** 9.1 (Poziomy granic odpowiedzialności · Kryteria wyznaczania granic)
**Technika:** Extract Method, Move Method, wejście modułu zamiast publicznych stałych; cztery pytania ze slajdu 9.1
**Kod:** `start/orders/OrderService.java`, `start/shipping/ShippingRates.java` · kontrakt (nie zmieniaj): `Checkout`, `Delivery`, `OrderSummary`, bezparametrowy konstruktor `ShopApp()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex01_free_shipping_boundary.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział wysyłki ustala cennik: dostawa standardowa 14,99 zł, darmowa od 200,00 zł, ekspres 24,99 zł zawsze. Cennik leży w module wysyłki jako publiczne stałe `ShippingRates`. Regułę stosuje jednak moduł zamówień, w dwóch miejscach:

```java
// orders/OrderService.summarize
if (delivery == Delivery.EXPRESS) {
    fee = ShippingRates.EXPRESS_FEE;
} else if (goodsValue.compareTo(ShippingRates.FREE_SHIPPING_THRESHOLD) >= 0) {
    fee = BigDecimal.ZERO;
} else {
    fee = ShippingRates.STANDARD_FEE;
}
// orders/OrderService.missingForFreeShipping - ten sam próg drugi raz
```

Wysyłka planuje zmiany: próg 250 zł dla przesyłek gabarytowych i darmowy ekspres w promocji. Każdą z nich trzeba będzie dziś wprowadzić w module zamówień, którego zespół o tych zmianach nie decyduje.

## Zadanie

Przenieś regułę darmowej dostawy do modułu `shipping`. Moduł zamówień ma pytać o wynik (opłatę, brakującą kwotę), a nie czytać stałe. Na koniec `ShippingRates` nie jest widoczne poza pakietem `shipping`.

Nie zmieniaj: kwot, komunikatów, kontraktu ani zachowania na progu.

## Kroki

1. **Odpowiedz na cztery pytania ze slajdu 9.1** dla reguły progu: kto zgłasza zmiany, co zmienia się razem, kto jest właścicielem danych (cennika), co musi być spójne natychmiast.
   **Dlaczego:** odpowiedzi wskazują właściciela reguły. Bez nich przeniesienie to tylko przestawianie kodu.
2. **Extract Method w `OrderService`:** wydziel `feeFor(goodsValue, delivery)` i użyj go w `summarize`. Uruchom testy.
   **Dlaczego:** reguła dostaje nazwę i jedno wejście, więc przeniesienie jest potem jednym ruchem.
3. **Utwórz `shipping.Shipping` i przenieś do niego `feeFor` (Move Method).** `OrderService` dostaje `Shipping` w konstruktorze, a `ShopApp` go tworzy. Uruchom testy.
   **Dlaczego:** reguła trafia do modułu, który jest właścicielem cennika i źródłem zmian.
4. **Przenieś `missingForFreeShipping`** do `Shipping` i użyj w nim tego samego warunku progu co w `feeFor`.
   **Dlaczego:** komunikat i opłata to ta sama wiedza. Dwie kopie progu rozjadą się przy pierwszej zmianie.
5. **Ukryj cennik:** `ShippingRates` bez `public`. Zaktualizuj stan bazowy w `StartTest.knownBoundaryViolations()` (zapadka wymaga usunięcia naprawionego naruszenia).
   **Dlaczego:** dopóki stałe są publiczne, ktoś znowu zastosuje regułę poza wysyłką.

## Na co uważać

- **Próg włącznie.** 200,00 zł to dostawa darmowa (`>= 0`). Przepisanie warunku na `goodsValue.compareTo(THRESHOLD) > 0` przy przenoszeniu wykrywa test `exactlyThresholdShipsFree`.
- **Kolejność warunków.** Ekspres jest sprawdzany przed progiem. „Uproszczenie”, w którym najpierw sprawdza się próg, daje darmowy ekspres powyżej 200 zł. Wykrywa to test `expressIsNeverFree`.
- **Dwie kopie progu.** Jeśli przeniesiesz tylko opłatę, komunikat „brakuje X zł” zostanie z własną kopią progu w zamówieniach. Test `nothingMissingFromThreshold` sprawdza, że obie reguły zgadzają się na progu, a zapadka (`ordersUseOnlyShippingEntryPoint`) nie przejdzie, dopóki zamówienia czytają `ShippingRates`.
- **Wywołanie w złą stronę.** `Shipping` nie może importować niczego z `orders` (test `shippingDoesNotDependOnOrders`).

## Gotowe, gdy

- `StartTest` jest zielony, a `knownBoundaryViolations()` w `StartTest` zwraca pusty zbiór.
- W pakiecie `orders` nie ma progu, stawek ani porównania z progiem.
- `ShippingRates` nie jest publiczne.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na dwie rzeczy:

- `Shipping.qualifiesForFreeShipping` to jedno miejsce warunku progu, używane przez opłatę i komunikat.
- `ShippingRates` jest `final` i pakietowe. Zmiana progu na 250 zł albo darmowy ekspres w promocji to zmiana tylko w pakiecie `shipping`.
