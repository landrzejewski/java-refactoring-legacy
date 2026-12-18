# m3/ex00 – Cennik dostawy zapisany w trzech miejscach

**Do sceny:** m3/s00 · **Slajdy:** 3 (bez numeru) – Projekt programu a koszt zmiany
**Technika:** ocena projektu według kosztu zmiany; Extract Class (Fowler)
**Kod:** `start/` · kontrakt (nie zmieniaj): `DeliveryDocuments`, `Parcel`, `Zone`, konstruktor `Delivery()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex00_delivery_zones.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Cennik dostawy jest prosty: LOCAL 9,99 zł, DOMESTIC 14,99 zł, EU 39,99 zł, a paczka cięższa niż 10 kg kosztuje 10 zł więcej. Znają go trzy miejsca sklepu:

- `CheckoutSummary`: koszt dostawy w podsumowaniu zamówienia (if/else, `BigDecimal`);
- `ShippingLabel`: kwota na etykiecie paczki (switch, grosze w `int`);
- `CourierInvoiceCheck`: kontrola faktur kuriera (mapa napisów, odwrócony warunek wagi).

Kurier podnosi cenę wysyłki do UE do 44,99 zł.

## Zadanie

1. **Najpierw ćwiczenie myślowe.** Zanim cokolwiek zmienisz, zapisz dla wersji `start`:
   - ile plików i ile linii trzeba poprawić przy zmianie ceny EU;
   - ile przy zmianie progu wagi z 10 kg na 15 kg;
   - co się stanie, jeśli pominiesz jedno miejsce.
2. **Potem refaktoryzacja.** Doprowadź kod do stanu, w którym obie zmiany to jedna poprawka w jednym pliku. Zachowanie się nie zmienia, ceny też.

Nie zmieniaj kontraktu ani konstruktora `Delivery()`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony (poza miarą, patrz „Gotowe, gdy”).

1. **Wydziel klasę `DeliveryTariff` z ceną dla strefy i dopłatą za wagę.** Wzoruj się na `CheckoutSummary`, bo ma najczytelniejszą postać.
   **Dlaczego:** reguła dostaje jednego właściciela, zanim zaczniesz usuwać kopie.
2. **Podmień kopie po jednej:** `CheckoutSummary`, potem `ShippingLabel`, potem `CourierInvoiceCheck`. Po każdej podmianie uruchom testy.
   **Dlaczego:** każda kopia ma inną postać granicy wagi. Jeśli test padnie, wiesz, która podmiana go zepsuła.
3. **Wróć do ćwiczenia myślowego** i policz edycje jeszcze raz.

## Na co uważać

- **Granica wagi w trzech postaciach** (`> 10`, `doubleValue() > 10.0`, `!(<= 10)`). Właściciel reguły musi zachować „powyżej 10 kg”. Ruch `>=` daje dopłatę dla paczki ważącej dokładnie 10 kg. Wykrywa go test `tenKilogramsIsNotHeavyAnywhere`.
- **Wiedza ukryta w `else` i `default`.** Wyszukanie słowa `EU` znajduje jedną kopię z trzech. Dlatego miara `filesToEdit` szuka ceny, a nie nazwy strefy.
- **Nie buduj silnika.** Konfiguracja cennika w pliku, wtyczki stref albo refleksja to projekt C ze sceny: jedna edycja, ale wiele typów do zrozumienia i błędy w czasie działania. Test `noReflection` pilnuje najprostszej postaci tego przerostu.
- **Porównanie kwot:** faktura kuriera może mieć zapis `39.990`. Porównuj przez `compareTo`, nie `equals` (test `courierInvoiceCheck`).

## Gotowe, gdy

- Wszystkie testy zachowania w `StartTest` są zielone.
- Po zmianie hooka `filesKnowingEuPrice()` w `StartTest` z 3 na 1 miara `filesToEdit` też jest zielona.
- Zmiana ceny EU albo progu wagi to jedna linia w `DeliveryTariff`.

## Rozwiązanie

`solution/DeliveryTariff.java` i trzy klasy, które z niego korzystają. Zwróć uwagę na trzy rzeczy:

- próg wagi ma nazwę (`HEAVY_FROM_KG`) i jedną postać warunku;
- `switch` bez `default` po strefach: nowa strefa w `Zone` nie skompiluje się bez ceny;
- rozwiązanie ma tylko jeden typ więcej niż start, a nie silnik.
