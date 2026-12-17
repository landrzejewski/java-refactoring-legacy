# Moduł 6, ćwiczenie 2. Zamówienie, które samo sprawdza swój status

**Techniki:** Replace State-Altering Conditionals with State, Replace Hard-coded Notifications with Observer · **Slajdy:** 6.7, 6.8
**Kod:** `start/Order.java`, `start/Shop.java` · **Test:** `mvn test -Dtest=OrderTest` (albo ⌃R w IntelliJ na klasie `OrderTest`)

## Sytuacja

`Order` to zamówienie w sklepie internetowym. Ma pięć operacji: `pay`, `ship`, `deliver`, `cancel`, `returnGoods`. Każda z nich zaczyna się od łańcucha `if` sprawdzającego pole `status`, potem zmienia status i od razu, na sztywno, wysyła powiadomienia: e-mail, SMS i wpis do dziennika audytu.

```java
public void cancel() {
    if (status == OrderStatus.NEW) {
        status = OrderStatus.CANCELLED;
        mailer.send(data.email(), "Zamowienie " + data.number() + " anulowane");
        audit.record(data.number() + " NEW -> CANCELLED");
    } else if (status == OrderStatus.PAID) {
        status = OrderStatus.CANCELLED;
        mailer.send(data.email(), "Zamowienie " + data.number() + " anulowane, zwrot " + data.amount() + " zl");
        audit.record(data.number() + " PAID -> CANCELLED");
    } else {
        throw new IllegalStateException("Zamowienie " + data.number() + ": nie mozna anulowac w stanie " + status);
    }
}
```

Co boli:

- reguły przejść (co wolno zrobić w którym statusie) są rozsiane po pięciu metodach; żeby odpowiedzieć na pytanie „co można zrobić z wysłanym zamówieniem?”, trzeba przeczytać całą klasę;
- `Order` zna trzy kanały powiadomień, więc dodanie powiadomienia push albo wyłączenie SMS to zmiana w logice zamówienia;
- format wpisu audytu (`"<numer> STARY -> NOWY"`) i warunek „klient podał telefon” są powtórzone w kilku metodach;
- jest jeden wyjątek od reguły, łatwy do przeoczenia: ponowne `deliver()` w statusie `DELIVERED` jest po cichu ignorowane (kurier czasem potwierdza doręczenie dwa razy).

## Zadanie

Przenieś reguły przejść do obiektów stanów (wzorzec Stan), a powiadomienia do odbiorców zdarzenia „zmienił się status” (wzorzec Obserwator), których rejestruje `Shop`. Zachowanie ma pozostać identyczne: te same przejścia, te same komunikaty wyjątków, te same powiadomienia w tej samej kolejności. Nie zmieniaj typów w pakiecie `ex02_orders` (`OrderDesk`, `ShopOrder`, `OrderData`, `OrderStatus`, `Mailer`, `SmsGateway`, `AuditLog`) ani konstruktora `Shop(Mailer, SmsGateway, AuditLog)`: z nich korzystają testy.

## Kroki

Zanim zaczniesz, przeczytaj w `OrderContract` test `operationNotAllowedInStatusChangesNothing`. To tabela przejść (slajd 6.7): każda para „status + operacja”, której tam nie ma, jest dozwolona i opisana w pozostałych testach. Po każdym kroku uruchom `OrderTest`. Grupa `Start` ma być zielona.

1. **Extract Method (⌥⌘M): `notAllowed(String action)` i `hasPhone()`.** Pierwsza metoda zwraca `IllegalStateException` z komunikatem `"Zamowienie <numer>: nie mozna <action> w stanie <status>"`, a w miejscu użycia piszesz `throw notAllowed("anulowac")`. Druga zastępuje powtórzony warunek `data.phone() != null && !data.phone().isBlank()`.
   **Dlaczego:** to drobny krok, ale dzięki niemu każda gałąź „nie wolno” to jedna linia, a w kroku 3 domyślna reakcja stanów będzie gotowym wywołaniem. Metoda zwraca wyjątek zamiast go rzucać, żeby kompilator widział `throw` w miejscu użycia.

2. **Replace Hard-coded Notifications with Observer.**
   - Utwórz rekord `StatusChange(OrderData order, OrderStatus from, OrderStatus to, String trackingNumber)` i interfejs `OrderListener { void onStatusChanged(StatusChange change); }`. W `Order` dodaj listę odbiorców, metodę `subscribe(OrderListener)` i metodę `moveTo(OrderStatus next)`, która tworzy zdarzenie, zmienia status i woła odbiorców po kolei. Zamień każde `status = X;` na `moveTo(X)`. W `ship` wywołaj `moveTo` dopiero po zapamiętaniu numeru przesyłki, bo zdarzenie go niesie.
   - Przenoś kanały po jednym, **zaczynając od e-maila**: klasa `EmailNotifier(Mailer)` wybiera treść na podstawie `change.to()` (a przy anulowaniu także `change.from()`, bo od niego zależy zwrot pieniędzy). Usuń wszystkie `mailer.send` z `Order` i zarejestruj odbiorcę w `Shop.open`: `order.subscribe(new EmailNotifier(mailer))`. Test. Potem `SmsNotifier(SmsGateway)` (razem z warunkiem `hasPhone`), test, i na końcu `AuditTrail(AuditLog)`, test.
   - Gdy `Order` nie używa już żadnej bramki, usuń z jego konstruktora parametry `mailer`, `sms`, `audit` (⌘F6 Change Signature). Teraz `Shop.open` jest jedynym miejscem, które składa zamówienie z odbiorcami.

   **Dlaczego:** `Order` ma wiedzieć, że zmienił się status, a nie kto o tym chce wiedzieć (slajd 6.8). Kolejność przenoszenia nie jest dowolna: `moveTo` woła zarejestrowanych odbiorców od razu, więc przeniesiony kanał wykonuje się przed kanałami, które są jeszcze wpisane na sztywno pod `moveTo`. Przeniesienie najpierw audytu dałoby kolejność AUDIT, EMAIL, SMS i test `wholeLifecycleSendsNotificationsInOrder` zrobi się czerwony. Odbiorców rejestruj w tej samej kolejności: e-mail, SMS, audyt. Nie łap wyjątków w pętli po odbiorcach: dziś awaria bramki SMS przerywa resztę, a status jest już zmieniony. Pilnuje tego test `statusChangesBeforeNotificationsAndFailedSmsStopsTheRest`.

3. **Replace State-Altering Conditionals with State.**
   - W `Order` utwórz prywatny interfejs `sealed interface State` z metodą `OrderStatus status()` i domyślnymi metodami `pay(Order)`, `ship(Order, String)`, `deliver(Order)`, `cancel(Order)`, `returnGoods(Order)`, które rzucają `order.notAllowed(...)`. Dodaj stany jako typy wyliczeniowe bez pól: `NewOrder`, `PaidOrder`, `ShippedOrder`, `DeliveredOrder` oraz `ClosedOrder` ze stałymi `CANCELLED` i `RETURNED`.
   - Zamień pole `OrderStatus status` na `State state` (`status()` zwraca `state.status()`), a `moveTo` niech przyjmuje `State`. Łańcuchy `if` mogą na razie porównywać `status()`.
   - Przenoś operacje po jednej: ciało `pay()` staje się `state.pay(this)`, a dozwolone przejście trafia do `NewOrder.pay`. Test. Potem `cancel` (`NewOrder` i `PaidOrder`), `ship`, `deliver`, `returnGoods`.

   **Dlaczego:** tabelę przejść da się teraz przeczytać z kodu stanów: każdy stan nadpisuje tylko to, co mu wolno, a reszta domyślnie rzuca wyjątek. Dwie pułapki. Po pierwsze, `DeliveredOrder.deliver` musi zostać nadpisany pustą metodą, bo domyślny wyjątek zmieniłby zachowanie (test `secondDeliveryConfirmationIsIgnored`). Po drugie, sprawdzenie numeru przesyłki należy do `PaidOrder.ship`: gdyby trafiło do `Order.ship` przed delegacją, zamówienie w statusie `NEW` z pustym numerem dostałoby inny wyjątek (test `statusIsCheckedBeforeTrackingNumber`). Stany nie mają własnych danych: numer przesyłki i dane zamówienia zostają w `Order`.

4. **Porządki.** `hasPhone` przenieś do `SmsNotifier` (F6 Move), a `notAllowed` i `moveTo` zostaw prywatne. Sprawdź importy `Order`.
   **Dlaczego:** `Order` nie importuje już `Mailer`, `SmsGateway` ani `AuditLog`. Nowy kanał to nowa klasa odbiorcy i jedna linia w `Shop.open`, bez dotykania logiki zamówienia.

## Gotowe, gdy

- `OrderTest` jest zielony (grupy `Start` i `Solution`).
- W `Order` nie ma `if` ani `switch` po statusie; każda publiczna operacja to jedna linia delegująca do stanu.
- `Order` nie zna `Mailer`, `SmsGateway` ani `AuditLog`; odbiorców rejestruje tylko `Shop.open`.
- Format wpisu audytu i warunek „klient podał telefon” występują w kodzie po jednym razie.

## Rozwiązanie

`solution/Order.java` (stany jako prywatne typy wyliczeniowe), `solution/StatusChange.java`, `solution/OrderListener.java`, `solution/EmailNotifier.java`, `solution/SmsNotifier.java`, `solution/AuditTrail.java` i `solution/Shop.java`. Zwróć uwagę na pustą metodę `DeliveredOrder.deliver` i na to, że `moveTo` zmienia stan przed powiadomieniem odbiorców, tak jak kod startowy.
