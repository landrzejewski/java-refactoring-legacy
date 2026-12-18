# m5/ex01 – Trzy przesyłki z tą samą wagą, numerem i adresem śledzenia

**Do sceny:** m5/s01 · **Slajdy:** 5.1
**Technika:** Pull Up Field, Pull Up Method, Pull Up Constructor Body (Fowler)
**Kod:** `start/Shipment.java`, `start/CourierShipment.java`, `start/LockerShipment.java`, `start/PickupShipment.java` · kontrakt (nie zmieniaj): `ShipmentView`; konstruktory trzech podklas `(String trackingNumber, BigDecimal weightKg, String code)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex01_shipment_pull_up.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`Shipment` jest pusta. `CourierShipment`, `LockerShipment` i `PickupShipment` mają po kopii pól `trackingNumber`, `weightKg`, `code`, metod dostępu i `trackingUrl()`. Każda kopia `trackingUrl()` jest zapisana inaczej: konkatenacja, `String.format`, `StringBuilder`.

Dział logistyki zmienia domenę strony śledzenia. Dziś to trzy zmiany, a pominięcie jednej wyśle klientów pod stary adres.

## Zadanie

Przenieś do `Shipment` to, co ma w każdej podklasie to samo znaczenie i działanie. Zostaw na dole to, co tylko wygląda tak samo.

Nie zmieniaj kontraktu ani sygnatur konstruktorów.

## Kroki

1. **Porównaj zachowanie trzech `trackingUrl()`.** Uruchom testy adresów. Sprawdź, czy kopie robią to samo, czy tylko podobnie.
   **Dlaczego:** porównuje się zachowanie, a nie zapis. Jedna kopia ma dodatkowy parametr.
2. **Pull Up Field: `trackingNumber` i `weightKg`.** Pola `private` w `Shipment`, konstruktor `Shipment(trackingNumber, weightKg)`, podklasy wołają `super(...)`. Usuń z podklas WSZYSTKIE deklaracje tych pól i metody dostępu.
   **Dlaczego:** `trackingUrl()` korzysta z numeru, więc pole musi być w górze przed metodą. Pole prywatne chroni hermetyzację, bo podklasy potrzebują tylko odczytu.
3. **Pull Up Method: `trackingUrl()`.** Wersja wspólna trafia do `Shipment`. Usuwaj kopie po jednej, uruchamiając testy. Kopię, która działa inaczej, zamień na nadpisanie korzystające z `super.trackingUrl()` (albo na krok metody szablonowej).
   **Dlaczego:** metodę przenosi się tylko, gdy jest poprawna dla każdej podklasy tego poziomu.
4. **Zostaw `code` i `label()` w podklasach.**
   **Dlaczego:** `code` to w każdej klasie co innego: numer listu przewozowego, kod paczkomatu, PIN odbioru. Zgodna nazwa i typ nie wystarczą.

## Na co uważać

- **Zostawione pole podklasy.** Jeśli dodasz `weightKg` w `Shipment`, a deklaracja w podklasie zostanie i to ją ustawi konstruktor, `weightKg()` z klasy bazowej zwróci `null`. Łapie to `weightForEverySubtype` – test woła przesyłki przez typ bazowy.
- **„To też kopia”.** `PickupShipment.trackingUrl()` dodaje `?pickup`. Usunięcie jej razem z innymi kopiami łapie `pickupTrackingUrlDiffers`.
- **`code` w górze.** Testy etykiet przejdą także po przeniesieniu `code`, bo wartości się nie zmieniają. To pułapka, której test nie wykryje: pole o trzech znaczeniach w klasie bazowej zaprasza do napisania wspólnej metody, która dla dwóch rodzajów będzie błędna.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `trackingNumber` i `weightKg` są zadeklarowane tylko w `Shipment` i są `private`.
- Jest jedna wspólna implementacja `trackingUrl()`; `code` jest w każdej podklasie osobno.

## Rozwiązanie

`solution/`: `Shipment` ma oba pola, metody dostępu i `trackingUrl()`. `PickupShipment` nadpisuje `trackingUrl()` jako `super.trackingUrl() + "?pickup"`. Zmiana domeny śledzenia to teraz jedna zmiana.
