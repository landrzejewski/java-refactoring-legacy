# m7/ex11 – `ship(order, true, false)`: flaga ekspresu, która wędruje przez trzy metody

**Do sceny:** m7/s11 · **Slajdy:** 7.11
**Technika:** Remove Flag Argument (Fowler), Introduce Enum, decyzja podjęta raz zamiast flagi przekazywanej dalej
**Kod:** `start/ShippingService.java` (klienci: `CheckoutShipping`, `ReturnPickup`) · kontrakt (nie zmieniaj): `Order`, `Shipment`, konstruktory wszystkich klas i metody `CheckoutShipping.shipFromForm`, `ReturnPickup.schedule`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex11_shipping_flags.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`ShippingService.ship(order, express, insured)` przekazuje flagę `express` do trzech metod prywatnych: `chooseCarrier`, `price` i `label`. Każda z nich ma własny `if (express)`. Logistyka chce wprowadzić dostawę tego samego dnia z innym przewoźnikiem, ceną i oznaczeniem etykiety. Dziś oznacza to drugą flagę w czterech sygnaturach i warunki `if (express) ... else if (sameDay) ...` w trzech miejscach.

## Zadanie

Zastąp flagę `express` typem `ShippingSpeed`, o którym decyduje się raz. Przewoźnik, cenę bazową i etykietę ma dostarczać sama wartość typu, a nie `if` w kolejnych metodach. Przełącz obu klientów i usuń starą metodę.

Nie zmieniaj:

- żadnego zlecenia wysyłki (`ShippingContractTest`);
- sygnatur `CheckoutShipping.shipFromForm` i `ReturnPickup.schedule`.

## Kroki

1. **Rozpoznaj rolę każdej flagi.** `express` wybiera wariant i jest pojęciem, które dostanie więcej wartości, więc zamienia się w `enum ShippingSpeed`. `insured` to dana z formularza, która dolicza opłatę i nie wędruje dalej, więc może zostać `boolean`.
   **Dlaczego:** sposób usunięcia zależy od roli parametru (tabela na slajdzie 7.11). Nie każdy `boolean` jest flagą sterującą.
2. **Dodaj `ShippingSpeed` i nową metodę `ship(Order, ShippingSpeed, boolean)`.** Stara metoda deleguje do nowej i dostaje `@Deprecated(forRemoval = true)`.
   **Dlaczego:** okres przejściowy pozwala przełączać klientów pojedynczo, a kompilator wskazuje, kto jeszcze używa starej metody.
3. **Przenieś zachowanie zależne od szybkości do wartości typu:** przewoźnik, cena bazowa, prefiks etykiety. Usuń `chooseCarrier`, `price(…, express, …)` i `label(…, express)`.
   **Dlaczego:** decyzja zapada raz, a dalej przekazywany jest obiekt wariantu. Dostawa tego samego dnia to wtedy jedna nowa wartość typu.
4. **Przełącz klientów.** W `CheckoutShipping` tłumaczenie pola formularza na typ odbywa się w jednym miejscu, na granicy systemu (`ShippingSpeed.fromCheckoutForm(expressChecked)`). `ReturnPickup` woła `ShippingSpeed.STANDARD`.
   **Dlaczego:** dana od użytkownika wchodzi do systemu jako `boolean` i jest tłumaczona na typ tam, gdzie wchodzi.
5. **Safe Delete starej metody.**

## Na co uważać

- **Zamiana flag przy przełączaniu.** `ship(order, false, true)` to „zwykła z ubezpieczeniem”, a nie „ekspres bez ubezpieczenia”. Tabela `everyFormCombination` sprawdza wszystkie cztery kombinacje.
- **Enum przekazywany przez trzy metody to ta sama flaga w innym przebraniu.** Jeśli `chooseCarrier(order, speed)` ma w środku `if (speed == EXPRESS)`, decyzja nadal zapada w złym miejscu. `SolutionTest.speedIsDecidedOnce` sprawdza, że `ShippingSpeed` przyjmuje tylko `ship`.
- **Reguła DHL powyżej 1000 zł** należy do wariantu ekspresowego. Wyłapie ją test `expensiveExpressGoesWithDhl`, jeśli zgubisz ją przy przenoszeniu.
- **Nie zamieniaj metody na cztery** (`shipExpressInsured`, `shipExpressUninsured`…). Przy kolejnej opcji byłoby ich osiem.

## Gotowe, gdy

- `ShippingContractTest` przechodzi dla Twojego kodu.
- `ShippingService` nie ma metody z dwoma parametrami `boolean`, a `ShippingSpeed` przyjmuje tylko `ship`. Sprawdzają to testy strukturalne w `SolutionTest`.
- Dodanie dostawy tego samego dnia wymagałoby zmiany tylko w `ShippingSpeed` (i w formularzu).

## Rozwiązanie

`solution/ShippingSpeed.java`, `solution/ShippingService.java`, `solution/CheckoutShipping.java`. Zwróć uwagę na `fromCheckoutForm`. To jedyne miejsce, w którym `boolean` z formularza zamienia się w typ, i leży na granicy systemu.
