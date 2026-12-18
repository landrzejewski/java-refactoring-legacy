# m9/ex08 – Nadanie paczki, które pada, gdy nie działa poczta

**Do sceny:** m9/s08 · **Slajdy:** 9.8 i 9.6 (tabela odczytowa aktualizowana zdarzeniami)
**Technika:** zdarzenie dziedzinowe zamiast wywołań, skrzynka nadawcza, idempotentni odbiorcy ze skrzynką odbiorczą
**Kod:** `start/shipping/Shipping.java`, `start/orders/OrderTracking.java` · kontrakt (nie zmieniaj): `Shipments`, `Database`, `Mailer`; konstruktor `ShippingApp(db, mailer, clock)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex08_shipment_events.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Magazyn nadaje paczkę u przewoźnika i wywołuje `Shipping.dispatch(shipmentId, trackingNumber)`. Moduł wysyłki zapisuje status `DISPATCHED`, a potem sam woła dwa moduły:

- powiadomienia: e-mail „Paczka do zamówienia Z1 w drodze: TRK-1”;
- moduł zamówień: `OrderTracking.markInTransit(shipmentId)`, czyli projekcję statusu zamówienia widoczną dla klienta.

`OrderTracking` dostaje tylko numer paczki, więc po zamówienie i numer przesyłki wraca do `Shipping.find`. Powstaje cykl `orders <-> shipping`, sklejony setterem w `ShippingApp`.

Gdy serwer poczty nie działa, magazyn dostaje błąd nadania, choć paczka już wyjechała, a status zamówienia nie dostaje numeru przesyłki. Dział obsługi klienta chce dodać SMS-y o nadaniu, a to kolejna zmiana w module wysyłki.

## Zadanie

Wysyłka ma publikować zdarzenie `ShipmentDispatched` przez skrzynkę nadawczą i nie znać odbiorców. Powiadomienia i projekcja statusu zamówienia rejestrują się jako odbiorcy. Muszą być idempotentne, bo przekaźnik dostarcza co najmniej raz.

Nie zmieniaj kontraktu ani treści e-maila.

## Kroki

1. **Przeczytaj `ShipmentEventsContractTest`.** Testy awarii rozgałęziają się po hooku `publishesEvents()`.
   **Dlaczego:** nadanie paczki niezależne od poczty to świadoma zmiana zachowania przy awarii. Gdy ją wprowadzisz, nadpisz hook w `StartTest`, żeby zwracał `true` (osobny commit).
2. **Zaprojektuj `ShipmentDispatched`.** Zdarzenie jest w czasie przeszłym, w module `shipping`, z danymi potrzebnymi odbiorcom: paczką, zamówieniem, klientem, numerem przesyłki i chwilą nadania. Ma też identyfikator zdarzenia.
   **Dlaczego:** odbiorca, który ma dane w zdarzeniu, nie wraca po nie do wydawcy. Znika cykl.
3. **Zapisz zdarzenie w skrzynce nadawczej w tej samej transakcji co zmianę statusu** (`shipping.dispatch`).
   **Dlaczego:** nie ma podwójnego zapisu. Wycofane nadanie nie zostawia zdarzenia, a udane nie gubi go.
4. **Dodaj przekaźnik (`deliverPendingEvents`).** Przekazuje niedostarczone wpisy przez szynę i oznacza je jako dostarczone. Nieudane zostawia na następny przebieg.
   **Dlaczego:** awaria poczty przestaje być awarią nadania. To spójność ostateczna: status zamówienia zaktualizuje się po przebiegu przekaźnika.
5. **Zrób odbiorców idempotentnymi.** Każdy ma skrzynkę odbiorczą zapisywaną w tej samej transakcji co swoja zmiana. Powiadomienia wysyłają e-mail wewnątrz tej transakcji.
   **Dlaczego:** zdarzenie wraca, gdy padnie inny odbiorca albo przekaźnik. Projekcja, która dopisuje numer do listy, i e-mail nie znoszą powtórek.

## Na co uważać

- **Polecenie przebrane za zdarzenie.** Zdarzenie `SendDispatchEmail` z gotową treścią e-maila to polecenie. Wysyłka nadal decydowałaby za powiadomienia.
- **Zapis do skrzynki poza transakcją.** Zdarzenie zapisane w osobnej transakcji, zatwierdzonej przed zmianą statusu, zostaje po wycofaniu nadania. Łapie to `rolledBackDispatchLeavesNothing`. Osobna transakcja po zmianie statusu przy awarii zgubi zdarzenie, a tego test nie symuluje: jedyną pewną ochroną jest jedna transakcja.
- **Częściowe przetworzenie.** Projekcja pada, gdy e-mail już poszedł. Ponowne dostarczenie trafia znowu do powiadomień. Odbiorcę bez skrzynki odbiorczej łapie `trackingFailureDoesNotDuplicateMail`.
- **Awaria przekaźnika po dostarczeniu, a przed oznaczeniem.** Łapie to `redeliveryIsIdempotent` (tylko w `SolutionTest`).
- **Projekcja wracająca po dane.** Gdy `OrderTracking` nadal woła wysyłkę, cykl zostaje. Łapie to `noCycleAndShippingDoesNotKnowReceivers`.

## Gotowe, gdy

- `StartTest` z hookiem `publishesEvents()` ustawionym na `true` i `SolutionTest` są zielone.
- Moduł `shipping` zależy tylko od `events`, a między modułami nie ma cykli.
- SMS o nadaniu to nowy odbiorca zarejestrowany w `ShippingApp`, bez zmian w `shipping`.

## Rozwiązanie

Rozwiązanie jest w `solution/`. Zwróć uwagę na trzy rzeczy:

- `ShipmentRow` jest pakietowy. Inne moduły dostają dane tylko w zdarzeniu, więc `Shipping.find` zniknęło z interfejsu modułu.
- Kolejność rejestracji odbiorców (powiadomienia przed projekcją) ma znaczenie tylko dla tego, kto „pierwszy” dostanie powtórkę. Poprawność zapewnia skrzynka odbiorcza, a nie kolejność.
- Przekaźnik nie pilnuje kolejności zdarzeń jednej paczki, bo moduł wysyłki publikuje jedno zdarzenie na paczkę. Gdy dojdzie `ShipmentDelivered`, trzeba dodać kolejność per agregat (scena m9/s08, krok 4).
