# m6/ex10 – Dwóch kurierów, dwa API, jedna metoda wysyłki

**Do sceny:** m6/s10 · **Slajdy:** 6.10
**Technika:** Unify Interfaces with Adapter (Kerievsky), adapter obiektowy
**Kod:** `start/ShippingService.java` · kontrakt (nie zmieniaj): `ShipmentBooking`, `Carrier`, `InPostClient` (+ `InPostResponse`), `DpdClient` (+ `DpdParcel`, `DpdRejectedException`), konstruktor `ShippingService(Carrier, InPostClient, DpdClient)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex10_carrier_adapter.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Magazyn zamawia kuriera przez `ShippingService.ship(orderId, weightGrams, postCode)`. API InPost przyjmuje wagę w gramach i kod pocztowy z myślnikiem, a błąd zgłasza kodem w odpowiedzi. API DPD przyjmuje kilogramy (`double`) i kod bez myślnika, a odrzucenie zgłasza wyjątkiem. Obie wiedze siedzą w jednej metodzie.

Logistyka chce dodać trzeciego kuriera (Orlen Paczka), a zespół zamówień – testować wysyłkę bez udawania dwóch API.

## Zadanie

Zdefiniuj interfejs celu `CarrierGateway` w języku sklepu (gramy, kod pocztowy z adresu, wynik: numer przesyłki albo powód odrzucenia) i schowaj każde API za własnym adapterem. Wybór adaptera ma być w jednym miejscu.

Nie zmieniaj formatu wyniku `ship` (`numer` albo `REJECTED: <powód>`) ani tego, co trafia do API kurierów.

## Kroki

1. **Przeczytaj `ShipmentBookingContractTest`.** Wypisz, co tłumaczy każda gałąź: jednostki, format kodu pocztowego, sposób zgłaszania odrzucenia.
   **Dlaczego:** podobna sygnatura nie oznacza takiego samego kontraktu – to, co dziś tłumaczy gałąź, musi przejść do adaptera.
2. **Utwórz `CarrierGateway` i wynik `Booking`** (numer przesyłki albo odrzucenie). Wyodrębnij obie gałęzie do metod o sygnaturze celu.
   **Dlaczego:** cel definiuje się z punktu widzenia klienta, zanim powstanie pierwszy adapter.
3. **Przenieś gałąź DPD do `DpdGateway`, uruchom testy, potem gałąź InPost do `InPostGateway`.**
   **Dlaczego:** jeden dostawca na krok – wiesz, który ruch zepsuł test.
4. **Wybierz adapter w jednym miejscu** (`CarrierGateways.forCarrier`) i przełącz `ShippingService` na `CarrierGateway`.

## Na co uważać

- **Jednostki.** `weightGrams / 1000` to dzielenie całkowite: 1500 g → 1 kg, 250 g → 0 kg. Łapią to `gramsAreConvertedToKilogramsExactly` i `lightParcel`.
- **Format danych należy do adaptera.** Myślnik usuwa się tylko dla DPD. Wspólna „normalizacja” kodu pocztowego przed wyborem kuriera zepsuje `sendsGramsAndPostCodeWithDash`.
- **Odrzucenie to nie awaria.** Łap tylko `DpdRejectedException` – `technicalFailurePropagates`.
- **Odrzucenie bez komunikatu.** Start skleja `"REJECTED: " + e.getMessage()`, więc wyjątek bez komunikatu daje `REJECTED: null`. Wynik, który rozpoznaje odrzucenie po tym, że powód nie jest `null`, zwróci wtedy `null` – `rejectionWithoutMessage`.
- **Wartość nieznana.** Stary kod wysyła InPostem wszystko, co nie jest `DPD`, także `null`. `switch (carrier)` rzuci `NullPointerException` – `nullCarrierMeansInPost`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `ShippingService` nie importuje `InPostResponse`, `DpdParcel` ani `DpdRejectedException`.
- Każde API jest używane w dokładnie jednej klasie adaptera.

## Rozwiązanie

`solution/`: `CarrierGateway`, `Booking`, `InPostGateway`, `DpdGateway`, `CarrierGateways`, `ShippingService`. Zwróć uwagę, że `Booking` nie ma pola „kod błędu InPost” – powód odrzucenia jest tekstem w języku sklepu, a pojęcia dostawcy kończą się w adapterze (warstwa antykorupcyjna).
