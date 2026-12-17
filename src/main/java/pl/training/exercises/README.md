# Ćwiczenia

Ćwiczenia do samodzielnej pracy uczestników: po trzy na każdy moduł od 3 do 9 i jedno duże ćwiczenie końcowe. Każde ćwiczenie ma własną, małą domenę (siłownia, parking, pizzeria...), żeby nie dało się przepisać kroków z warsztatu CineLegacy.

## Jak zbudowane jest ćwiczenie

```
exercises/m4/ex01_invoice/
  README.md        brief: Sytuacja, Zadanie, Kroki (z uzasadnieniem), Gotowe, gdy, Rozwiązanie
  *.java           kontrakt ćwiczenia: punkt wejścia i typy danych, z których korzystają testy (nie zmieniaj)
  start/           kod do refaktoryzacji - tu pracujesz
  solution/        rozwiązanie wzorcowe - zajrzyj dopiero po skończeniu
src/test/java/pl/training/exercises/m4/ex01_invoice/
  InvoiceContract  testy zachowania (wspólne dla start i solution)
  InvoiceTest      uruchamia kontrakt w dwóch grupach: Start (Twój kod) i Solution
```

## Jak pracować

1. Przeczytaj `README.md` ćwiczenia i uruchom jego test, np. `mvn test -Dtest=InvoiceTest` (Windows tak samo), albo ⌃R w IntelliJ na klasie testu. Na początku wszystko jest zielone.
2. Wykonuj kroki z briefu w `start/`. Po każdym kroku uruchom test: grupa `Start` ma być zielona. Gdy zrobi się czerwona, cofnij ostatni ruch (⌘Z), zamiast go naprawiać.
3. Testy korzystają tylko z kontraktu, więc wnętrze `start/` możesz przebudować dowolnie. Jeśli brief mówi o świadomej zmianie zachowania albo o kontroli, którą trzeba włączyć dla `start` (np. granice modułów w m9), robisz to osobnym krokiem, tak jak brief opisuje.
4. Na koniec porównaj swój kod z `solution/`. Rozwiązanie wzorcowe nie jest jedynym dobrym: liczy się, czy testy są zielone i czy umiesz uzasadnić każdy krok.

Wszystkie ćwiczenia naraz: `mvn test -Dtest='pl.training.exercises.**'`.

## Spis

| Moduł | Ćwiczenie | Techniki | Test |
| --- | --- | --- | --- |
| 3. Zasady dobrego projektowania | [ex01_gympass](m3/ex01_gympass/README.md) Cena karnetu w dwóch wersjach | DRY wiedzy, KISS, YAGNI | `GymPassTest` |
| | [ex02_library](m3/ex02_library/README.md) Biblioteka, w której każdy zmienia tę samą klasę | SRP według aktora, OCP na wybranej osi, spójność i sprzężenie | `LibraryTest` |
| | [ex03_shop_checkout](m3/ex03_shop_checkout/README.md) Kontroler, który robił wszystko | DIP, porty i adaptery, czysta architektura, korzeń kompozycji | `CheckoutTest` |
| 4. Podstawowe refaktoryzacje | [ex01_invoice](m4/ex01_invoice/README.md) Faktura, której nikt nie chce czytać | Rename, Extract Constant, Extract Variable, Extract Method | `InvoiceTest` |
| | [ex02_parking](m4/ex02_parking/README.md) Parking, który liczy za bilet | Move Method, Move Field, Extract Class | `ParkingTest` |
| | [ex03_restaurant](m4/ex03_restaurant/README.md) Rezerwacje, które można dopisać bokiem | Encapsulate Field / Collection / Conditional, Inline Variable / Method | `RestaurantTest` |
| 5. Refaktoryzacje hierarchii klas | [ex01_payroll](m5/ex01_payroll/README.md) Etatowiec i kontraktor, czyli dwa razy to samo | Pull Up Field / Method, Extract Superclass | `PayrollTest` |
| | [ex02_fleet](m5/ex02_fleet/README.md) Flota, w której każdy pojazd jest trochę ciężarówką | Push Down, Extract Subclass, Collapse Hierarchy | `FleetTest` |
| | [ex03_warehouse](m5/ex03_warehouse/README.md) Rejestr magazynowy, który jest listą | Extract Interface, Replace Inheritance with Composition | `WarehouseTest` |
| 6. Refaktoryzacje do wzorców | [ex01_shipping](m6/ex01_shipping/README.md) Czterech przewoźników w czterech instrukcjach switch | Replace Type Code with Class, Polymorphism, Strategy | `ShippingTest` |
| | [ex02_orders](m6/ex02_orders/README.md) Zamówienie, które samo sprawdza swój status | State, Observer | `OrderTest` |
| | [ex03_pizzeria](m6/ex03_pizzeria/README.md) Pizza z ośmioma parametrami | Decorator, Builder, Factory | `PizzeriaTest` |
| 7. Zaawansowane refaktoryzacje | [ex01_payroll_tax](m7/ex01_payroll_tax/README.md) Pasek wynagrodzenia z jednej metody | Introduce Parameter Object, Remove Boolean Parameters, Extract Method Object, Break Method | `PayrollTaxTest` |
| | [ex02_insurance_claim](m7/ex02_insurance_claim/README.md) Zgłoszenie szkody na dnie strzałki | Remove Arrowhead, Return ASAP, Remove Double Negative, Design by Contract | `ClaimTest` |
| | [ex03_clinic](m7/ex03_clinic/README.md) Przychodnia w jednej klasie | Break Dependencies, Remove Middle Man, Remove Duplication, Remove God Classes | `ClinicTest` |
| 8. Strategie i dobre praktyki | [ex01_rates](m8/ex01_rates/README.md) Nowy dostawca kursów bez dnia przerwy | Branch by Abstraction | `RatesTest` |
| | [ex02_quotes](m8/ex02_quotes/README.md) Cennik przesyłek przejmowany typ po typie | Strangler Fig, Parallel Run | `QuotesTest` |
| | [ex03_customers](m8/ex03_customers/README.md) Imię i nazwisko w osobnych kolumnach, bez przerwy w działaniu | Expand and Contract, wdrożenie etapowe | `CustomersTest` |
| 9. Od monolitu do modułów | [ex01_store_modules](m9/ex01_store_modules/README.md) Herbaciarnia podzielona według techniki | pakiety według biznesu, API modułu | `StoreTest` |
| | [ex02_order_aggregate](m9/ex02_order_aggregate/README.md) Zamówienie hurtowe, które każdy może popsuć | agregat, obiekty wartości, niezmienniki | `PurchaseOrderTest` |
| | [ex03_billing_events](m9/ex03_billing_events/README.md) Rozliczenia, które wołają wszystkich | zdarzenia między modułami, skrzynka nadawcza | `BillingTest` |
| Ćwiczenie końcowe | [finale](finale/README.md) Wypożyczalnia sprzętu | wszystko z modułów 3-9, bez gotowych kroków i bez rozwiązania | `RentalCharacterizationTest` |
