# m9/ex05 – Kody przewoźnika rozsiane po module wysyłki

**Do sceny:** m9/s05 · **Slajdy:** 9.5
**Technika:** warstwa antykorupcyjna (anticorruption layer, Evans), własny model kontekstu odbiorcy
**Kod:** `start/ShippingDesk.java`, `start/ShipmentService.java`, `start/CustomerMessages.java`, `start/ReturnPolicy.java` · kontrakt (nie zmieniaj): `ShippingOperations`, `CarrierEvent`, konstruktor `ShippingDesk()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex05_carrier_acl.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Moduł wysyłki dostaje od zewnętrznego przewoźnika zdarzenia śledzenia `CarrierEvent` z kodami `PU`, `TRN`, `OFD`, `DLV`, `DLP`, `EXC` i `RTS`. Te kody krążą po całym module, który jest **konformistą**, bo przyjął model dostawcy bez tłumaczenia:

- `ShipmentService` przechowuje `CarrierEvent` i rozpoznaje doręczenie po `"DLV"` i `"DLP"`;
- `CustomerMessages` wybiera tekst powiadomienia `switch`-em po kodzie;
- `ReturnPolicy` liczy termin zwrotu i ma własny zbiór „kodów doręczenia”.

Przewoźnik zapowiedział nową wersję API z innymi kodami. Na przewoźnika nie mamy wpływu, a dziś ta zmiana dotknie trzech klas, z których dwie zawierają tę samą regułę „co jest doręczeniem”.

## Zadanie

Wprowadź własny model stanu przesyłki (np. `ShipmentStatus`) i tłumacza `CarrierTranslator`, który jako jedyny zna kody przewoźnika. Reszta modułu ma pracować na własnym modelu.

Nie zmieniaj `CarrierEvent`, `ShippingOperations`, tekstów powiadomień ani terminu zwrotu.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Przeczytaj `CarrierAclContractTest`.** Przy każdym kodzie przewoźnika zapisz, co oznacza w języku sklepu: w drodze, wydana kurierowi, doręczona, w paczkomacie, nieudana próba, zwrot.
   **Dlaczego:** model odbiorcy powstaje z jego języka, a nie z kodów dostawcy. `DLV` i `DLP` to dla sklepu dwa stany, ale oba są doręczeniem.
2. **Utwórz `ShipmentStatus` (enum) i rekord ze stanem i datą** (np. `TrackingUpdate`). Doręczenie w rozumieniu sklepu zapisz raz, jako metodę `isDelivered()` w enumie.
   **Dlaczego:** dwie kopie reguły „co jest doręczeniem” (`ShipmentService` i `ReturnPolicy`) to jedna wiedza, która powinna mieć jedno miejsce.
3. **Napisz `CarrierTranslator.translate(CarrierEvent)`.** `ShippingDesk.onCarrierEvent` tłumaczy zdarzenie i przekazuje dalej już własny model. Zapadki w `StartTest` zgłoszą tłumacza jako nowy plik znający kody i `CarrierEvent`: dopisz `CarrierTranslator` do obu stanów bazowych, bo to zamierzone miejsce tej wiedzy.
   **Dlaczego:** tłumacz stoi na granicy kontekstu. Wszystko, co jest za nim, jest niezależne od przewoźnika.
4. **Przełączaj klasy po jednej:** `ShipmentService`, potem `CustomerMessages`, potem `ReturnPolicy`. Po każdej uruchom testy i usuń przełączoną klasę ze stanów bazowych w `StartTest` (zapadka wymaga usunięcia naprawionego wpisu).
   **Dlaczego:** każde przełączenie to jeden przebieg testów. Jeśli coś pęknie, wiesz, która klasa.
5. **Usuń nadpisania stanu bazowego ze `StartTest`.** Po przełączeniu wszystkich klas stan bazowy jest równy wartościom docelowym z klasy kontraktu (`CarrierTranslator` oraz `CarrierTranslator` i `ShippingDesk`), więc nadpisania nie są już potrzebne.

## Na co uważać

- **Nieznany kod.** Przewoźnik dodaje kody bez uprzedzenia (w teście `HLD`, wstrzymana w oddziale). Start traktuje je jak „w drodze”. Tłumacz przez `ShipmentStatus.valueOf(code)` albo `switch` bez `default` zgłosi wyjątek i zatrzyma obsługę zdarzeń. Wykrywa to `unknownCarrierCodeMeansInTransit`.
- **Paczkomat też jest doręczeniem.** Jeśli przy przenoszeniu reguły do enuma uznasz za doręczenie tylko `DELIVERED`, termin zwrotu dla paczkomatów przestanie biec. Wykrywa to `parcelLockerCountsAsDelivered`.
- **Tłumacz tylko z nazwy.** Jeśli `ShipmentService` dalej trzyma `CarrierEvent`, a tłumacz tylko „pomaga”, model dostawcy przecieka. Wykrywa to `onlyEntryPointAndTranslatorKnowCarrierEvent`.
- **Nie kopiuj kodów przewoźnika do własnego enuma** (`ShipmentStatus.DLV`). Wtedy enum jest tylko przemianowanym modelem dostawcy i zmieni się razem z nim.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Literał `"DLV"` występuje w jednym pliku, czyli w tłumaczu (`onlyTranslatorKnowsCarrierCodes`).
- `CarrierEvent` znają tylko `ShippingDesk` i tłumacz.
- Reguła „co jest doręczeniem” jest zapisana raz.

## Rozwiązanie

Rozwiązanie jest w `solution/`. Zwróć uwagę na trzy rzeczy:

- `CarrierTranslator.statusFor` to jedyne miejsce kodów przewoźnika. Ma jawną gałąź domyślną z komentarzem, dlaczego nieznany kod oznacza „w drodze”.
- `ShipmentStatus.isDelivered()` łączy dwie kopie reguły.
- Nowa wersja API przewoźnika oznacza zmianę jednej klasy. `CustomerMessages` używa wyczerpującego `switch` po enumie, więc nowy stan we własnym modelu wymusi decyzję w kompilatorze.
