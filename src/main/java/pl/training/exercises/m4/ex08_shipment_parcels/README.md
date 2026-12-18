# m4/ex08 – Paczki w przesyłce: lista oddana klientom i limit wagi pilnowany w jednym miejscu

**Do sceny:** m4/s08 · **Slajdy:** 4.8
**Technika:** hermetyzacja kolekcji / Encapsulate Collection
**Kod:** `start/Shipment.java`, `start/PackingStation.java`, `start/DamageDesk.java` · kontrakt (nie zmieniaj): `ShipmentView`, `Parcel`, konstruktory i metody publiczne trzech klas
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex08_shipment_parcels.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Kurier przyjmuje przesyłkę do 31,5 kg. Limitu pilnuje tylko `PackingStation`. `Shipment.parcels()` oddaje wewnętrzną listę, a suma wagi jest przechowywana: każdy, kto zmienia listę, musi wywołać `recalculateWeight()`. `DamageDesk` wyjmuje uszkodzone paczki tą samą drogą.

Magazyn chce dodać drugie stanowisko pakowania (dla zwrotów). Dziś musiałoby skopiować limit, a gdyby o nim zapomniało, kurier odrzuci przesyłkę na rampie.

## Zadanie

Przenieś zmiany listy paczek i limit wagi do `Shipment`. Getter ma być tylko do odczytu, ale dopiero po przełączeniu klientów.

## Kroki

1. **`addParcel` i `removeParcel` w `Shipment`.** `addParcel` sprawdza limit z tym samym komunikatem co stanowisko. Obie metody przeliczają wagę.
   **Dlaczego:** reguły zbierają się przy danych, a nowe metody obok starych niczego nie psują.
2. **Przełącz `PackingStation` i `DamageDesk`.** `recalculateWeight` robi się prywatne.
   **Dlaczego:** to musi się stać przed zmianą gettera (slajd „Widok, kopia i niezmienna kopia”).
3. **Getter `List.copyOf`.** Dopisz w `StartTest` test, że zapis przez `parcels()` rzuca wyjątek, jak `SolutionTest.parcelsAreReadOnlyCopy`.
   **Dlaczego:** to zmiana zachowania dla kodu, który pisał przez getter. Osobny commit i osobny test.

## Na co uważać

- **Kolejność.** Jeśli zmienisz getter, zanim przełączysz `DamageDesk`, wyjęcie paczki rzuci `UnsupportedOperationException` (sprawdzone na kopii rozwiązania: `weightFollowsPackingAndRemoval`). Przy `new ArrayList<>(parcels)` błąd byłby cichy: paczka zostałaby w przesyłce.
- **Granica limitu.** Dokładnie 31,5 kg wolno (`limitIsInclusive`), więc nie zamieniaj `>` na `>=` przy przenoszeniu.
- **Komunikat.** Obsługa błędów na stanowisku wyświetla treść wyjątku, więc `overweightIsRejected` sprawdza ją dokładnie.

## Gotowe, gdy

- `StartTest` jest zielony.
- Nikt poza `Shipment` nie zmienia listy paczek ani nie woła przeliczenia wagi.
- `parcels()` zwraca kopię tylko do odczytu.

## Rozwiązanie

`solution/`. `SolutionTest` ma dodatkowy test `parcelsAreReadOnlyCopy`: getter rzuca przy zapisie i nie widzi paczek dodanych później.
