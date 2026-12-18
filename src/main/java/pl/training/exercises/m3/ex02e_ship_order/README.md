# m3/ex02e – Nadanie paczki, które tworzy klienta API kuriera

**Do sceny:** m3/s02e · **Slajdy:** 3.2 (Zasada odwrócenia zależności · DIP a wstrzykiwanie zależności)
**Technika:** wstrzykiwanie przez konstruktor, Extract Interface z portem w pakiecie reguł
**Kod:** `start/shipping/ShipOrder.java`, `start/courier/DpdApiClient.java` · kontrakt (nie zmieniaj): `Shipping`, `CourierHttp`, `ShippingApp.create(CourierHttp)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex02e_ship_order.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`shipping.ShipOrder` zawiera reguły nadania paczki: walidację adresu i interpretację wyniku. W konstruktorze tworzy też `new DpdApiClient(http)` i używa technicznego rekordu `DpdShipment`. Sklep negocjuje umowę z drugim kurierem. Dziś zmiana kuriera oznacza zmianę reguł wysyłki, a tych reguł nie da się przetestować bez symulowania API HTTP kuriera (żądania JSON i formatu odpowiedzi).

## Zadanie

Odwróć zależność tak, żeby moduł `shipping` nie importował niczego z `courier`. Zachowanie, komunikaty i format żądania do kuriera zostają.

## Kroki

1. **Najpierw samo wstrzyknięcie.** Niech `ShipOrder` przyjmuje `DpdApiClient` w konstruktorze, a tworzy go `ShippingApp`. Uruchom testy.
   **Dlaczego:** zobaczysz pułapkę ze slajdu. Testy zachowania przechodzą, a `rulesDoNotDependOnCourier` (przy hooku ustawionym na `false`) dalej pokazuje `shipping -> courier`. DI to nie DIP.
2. **Port w pakiecie reguł.** Utwórz `shipping.CourierBooking` i `shipping.Booking`, nazwane językiem wysyłki („rezerwacja kuriera”, „list przewozowy”), a nie językiem DPD.
   **Dlaczego:** abstrakcję posiada strona wysokiego poziomu.
3. **`DpdApiClient` implementuje port.** Parsowanie odpowiedzi zostaje w adapterze, a `DpdShipment` znika. `ShipOrder` przyjmuje `CourierBooking`.
4. **W `StartTest` ustaw `shippingDependsOnCourier()` na `false`.**

## Na co uważać

- **DI zamiast DIP.** Po kroku 1 kod wygląda porządnie, ale test kierunku dalej pokazuje naruszenie.
- **Port w złym pakiecie.** `CourierBooking` w `courier` nie odwraca niczego, a test kierunku to wykryje.
- **Typ techniczny w sygnaturze portu.** Jeśli port zwraca `DpdShipment`, reguły dalej znają kuriera.
- **Walidacja przed wywołaniem kuriera** (test `blankAddress`): nic nie może pójść do API przy pustym adresie.

## Gotowe, gdy

- `StartTest` jest zielony z hookiem `shippingDependsOnCourier()` ustawionym na `false`.
- Reguły wysyłki da się przetestować z lambdą `(orderId, address) -> new Booking(...)`.

## Rozwiązanie

`solution/shipping/` (reguły i port) oraz `solution/courier/DpdApiClient.java` (adapter). `ShippingApp` jest jedynym miejscem, które zna obie strony.
