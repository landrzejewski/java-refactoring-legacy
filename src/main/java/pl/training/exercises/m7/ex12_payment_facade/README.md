# m7/ex12 – Fasada płatności, która wygląda na zbędnego pośrednika

**Do sceny:** m7/s12 · **Slajdy:** 7.12
**Technika:** Remove Middle Man albo Hide Delegate: decyzja o kierunku (Fowler), fasada modułu (punkt 9.3)
**Kod:** `start/payments/PaymentFacade.java`, `start/checkout/CheckoutService.java`, `start/checkout/OrderTracking.java` · kontrakt (nie zmieniaj): `PaymentGateway`, `GatewayTimeout`, konstruktory i publiczne metody `CheckoutService` i `OrderTracking`, konstruktor `PaymentFacade(PaymentGateway)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex12_payment_facade.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Moduł płatności (`payments`) ma klasę `PaymentFacade` z trzema operacjami. `capture` i `status` tylko przekazują wywołanie do operatora płatności, a `authorize` dodatkowo ponawia je do trzech razy przy przekroczeniu czasu. Fasada ma też metodę `gateway()`, dodaną „na chwilę, dla wygody”, i kod kasy (`checkout`) od tamtej pory obciąża kartę przez `payments.gateway().capture(...)`.

Na przeglądzie kodu padła propozycja: „to pośrednik, usuńmy go, przecież i tak połowa kodu woła operatora bezpośrednio”. Za kwartał zmieniamy operatora płatności.

## Zadanie

Zdecyduj, czy usunąć pośrednika (Remove Middle Man), czy domknąć go (Hide Delegate), i przeprowadź tę decyzję. Zachowanie z `PaymentFacadeContractTest` (liczba prób, kolejność wywołań operatora) ma zostać bez zmian.

## Kroki

1. **Dla każdej metody fasady sprawdź, czy tylko przekazuje wywołanie** (krok 1 procedury ze slajdu 7.12). Zapisz wynik:

   | metoda | tylko przekazuje? | co robi poza tym |
   | --- | --- | --- |
   | `authorize` | nie | ponawia do 3 prób przy `GatewayTimeout` |
   | `capture` | tak | – |
   | `status` | tak | – |
   | `gateway()` | – | odsłania wnętrze modułu |

   **Dlaczego:** pośrednik bywa niewinny tylko z wyglądu. Usunięcie go razem z ponawianiem zmieni zachowanie płatności.
2. **Ustal rolę klasy.** `PaymentFacade` to jedyne wejście do modułu płatności. Ukrywa, z jakim operatorem i jakim protokołem rozmawiamy.
   **Dlaczego:** pośrednik na granicy modułu jest fasadą (punkt 9.3). Jego usunięcie rozlałoby wiedzę o operatorze po kodzie kasy, a zmiana operatora za kwartał dotknęłaby wszystkich klientów.
3. **Decyzja: fasada zostaje, domykamy przeciek.** Przełącz `CheckoutService` z `payments.gateway().capture(...)` na `payments.capture(...)`, potem `OrderTracking` z `payments.gateway().status(...)` na `payments.status(...)`. Uruchom testy po każdym kliencie.
   **Dlaczego:** to ukrycie delegata, czyli kierunek odwrotny do usunięcia pośrednika. Właściwy kierunek zależy od tego, co dziś obniża koszt zmian.
4. **Usuń `gateway()` (Safe Delete).**
   **Dlaczego:** po przełączeniu klientów nikt jej nie potrzebuje, a jej istnienie zaprasza do ponownego obejścia fasady.

## Na co uważać

- **Usunięcie fasady gubi ponawianie.** Jeśli kasa zacznie wołać `PaymentGateway.authorize` bezpośrednio, pierwsze przekroczenie czasu kończy płatność. Wyłapie to `retriesTimeouts`.
- **Przenosząc ponawianie, nie zmień liczby prób.** Pętla `attempt < ATTEMPTS` zamiast `<=` daje dwie próby. Wyłapie to `givesUpAfterThreeAttempts`.
- **„Dwie z trzech metod delegują 1:1” to niewystarczający powód, by usunąć klasę.** Liczy się rola: granica modułu i szew testowy (punkt 7.1), przez który testy podstawiają operatora.
- **Nie dodawaj do fasady nowych zadań przy okazji** (np. logowania przy `capture`). To zmiana zachowania na osobny commit.

## Gotowe, gdy

- `PaymentFacadeContractTest` przechodzi dla Twojego kodu.
- `PaymentFacade` nie ma publicznej metody zwracającej `PaymentGateway`.
- Kod w pakiecie `checkout` nie zawiera `gateway()` ani importu `PaymentGateway`. Oba warunki sprawdzają testy w `SolutionTest`.

## Rozwiązanie

`solution/payments/PaymentFacade.java` i dwie klasy w `solution/checkout/`. Rozwiązanie niczego nie usuwa poza `gateway()`, i to jest jego sedno. Javadoc fasady zapisuje decyzję: co zostaje i dlaczego. Taki zapis przyda się przy następnym przeglądzie, na którym ktoś znów zaproponuje usunięcie „zbędnego pośrednika”.
