# m4/ex05 – Terminy doręczeń: serwis zazdrosny o dane przesyłki, czas doręczenia skopiowany od przewoźnika

**Do sceny:** m4/s05 · **Slajdy:** 4.5
**Technika:** przeniesienie metody / Move Method, przeniesienie pola / Move Field
**Kod:** `start/DeliverySlaService.java`, `start/Shipment.java`, `start/Carrier.java`, `start/ServiceLevel.java`, `start/ShippingModule.java` · kontrakt (nie zmieniaj): `Deliveries`, konstruktor `ShippingModule()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex05_delivery_sla.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział obsługi klienta codziennie przegląda spóźnione przesyłki. `DeliverySlaService.isLate(Shipment, today)` korzysta wyłącznie z danych przesyłki: daty nadania, daty doręczenia i liczby dni. Ta liczba jest kopiowana od przewoźnika przy nadaniu do publicznego pola `Shipment.slaDays`, choć to cecha warunków usługi przewoźnika (`ServiceLevel`).

Przewoźnicy zapowiadają nowe cenniki z innymi czasami doręczenia. Zespół chce, żeby czas doręczenia miał jedno źródło. Przesyłki już w drodze mają jednak zachować termin, na który je nadano.

## Zadanie

Przenieś ocenę spóźnienia do `Shipment`, a czas doręczenia z pola `int` do warunków usługi. Zachowaj obsługę nieznanych przesyłek i terminy przesyłek w drodze.

## Kroki

1. **Move Method.** F6 na `DeliverySlaService.isLate`, cel: `Shipment`. Serwis zostaje z `shipment != null && shipment.isLate(today)`.
   **Dlaczego:** metoda używa tylko danych przesyłki (Information Expert). Delegacja z ochroną przed `null` niczego nie zmienia dla klientów.
2. **Klienci.** `ShippingModule.isLate` i pętla `lateShipments` pytają przesyłkę wprost, z ochroną przed `null`. Delegująca metoda serwisu znika, a `lateShipments` zostaje w serwisie.
   **Dlaczego:** pętla koordynuje listę i opis z przewoźnikiem, więc nie należy do pojedynczej przesyłki.
3. **Hermetyzacja pola.** `slaDays` → `private`, odczyt przez `slaDays()`.
   **Dlaczego:** pierwszy krok Move Field. Wszystkie odczyty przechodzą przez jedno miejsce.
4. **Move Field.** Przesyłka trzyma `ServiceLevel` z chwili nadania, a `slaDays()` czyta z niego. Pole `int` znika.
   **Dlaczego:** `ServiceLevel` jest niezmienny, a nowy cennik to nowy obiekt. Przesyłka w drodze wskazuje stare warunki.

## Na co uważać

- **`null`.** `shipments.get(id).isLate(today)` rzuca NPE dla nieznanej przesyłki. Łapią to `unknownShipmentIsNotLate` i `lateShipmentsSkipUnknown`.
- **Znaczenie danych.** `slaDays()` jako `carrier.serviceLevel().slaDays()` czyta **aktualny** cennik. Nowy cennik przesunie wtedy termin przesyłek w drodze. Łapie to `slaChangeDoesNotAffectShipmentsInTransit` (sprawdzone na kopii rozwiązania).
- **Granica.** `isAfter(deadline)`: ostatni dzień terminu to jeszcze nie spóźnienie (`lastDayIsStillOnTime`).

## Gotowe, gdy

- `StartTest` jest zielony.
- `Shipment` ma `isLate(LocalDate)`, a w serwisie zostało tylko `lateShipments`.
- W `Shipment` nie ma pola `int slaDays`. Termin pochodzi z `ServiceLevel`.

## Rozwiązanie

`solution/`. Zwróć uwagę, że `Shipment` dalej zna `Carrier`, bo potrzebuje go raport. Termin czyta jednak z `ServiceLevel` zapamiętanego przy nadaniu, a nie z przewoźnika.
