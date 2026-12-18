# m4/ex06 – Przesyłka z czterema polami `recipient...`: wyodrębnienie adresu

**Do sceny:** m4/s06 · **Slajdy:** 4.6
**Technika:** wyodrębnienie klasy / Extract Class, obiekt wartości
**Kod:** `start/Shipment.java`, `start/DispatchDesk.java` · kontrakt (nie zmieniaj): `ShipmentView`, `Dispatching`, konstruktory `Shipment(String, String, String, String, String, String)` i `DispatchDesk()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex06_shipment_address.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`Shipment` ma obok `recipientName` cztery pola adresu ze wspólnym przedrostkiem: `recipientStreet`, `recipientCity`, `recipientPostalCode` i `recipientCountry`. Reguła „przesyłka krajowa” (`"PL".equalsIgnoreCase(...)`) jest zapisana dwa razy w `DispatchDesk` i raz w `Shipment.label()`. Strefę sortowni liczy `DispatchDesk` z pierwszej cyfry kodu pocztowego.

Magazyn chce dodać przesyłki do Czech i Słowacji z osobną strefą. Dziś trzeba zmienić trzy miejsca, z których żadne nie jest „adresem”.

## Zadanie

Wyodrębnij klasę `Address` z polami adresu i regułami, które używają tylko ich: kraj krajowy, strefa, linie etykiety. Klienci `Shipment` mają działać bez zmian.

## Kroki

1. **Nowa klasa i pole.** `Address` z jednym polem (np. `street`), pole `address` w `Shipment`, getter `recipientStreet()` deleguje.
   **Dlaczego:** najmniejszy krok, po którym testy coś sprawdzają.
2. **Pozostałe pola po jednym.** Testy po każdym.
   **Dlaczego:** każde pole to osobne przeniesienie (4.5).
3. **Metody.** `isDomestic()`, `postalZone()` i linie etykiety idą do `Address`. `DispatchDesk` i `Shipment.label()` pytają adres.
   **Dlaczego:** bez metod `Address` byłby klasą danych, a reguła kraju zostałaby powtórzona u klientów.
4. **Obiekt wartości.** `Address` jako rekord, `Shipment.address()` go wystawia.
   **Dlaczego:** niezmienny adres można wystawić bez ryzyka, że ktoś zmieni go z pominięciem przesyłki.

## Na co uważać

- **Strefa dla zagranicy.** `postalZone()` bez sprawdzenia kraju daje dla Berlina (`10115`) `STREFA-1`. Łapie to `depotZone` (sprawdzone na kopii rozwiązania).
- **Wielkość liter kraju.** `"pl"` to też Polska (`carrierDependsOnCountry`). Nie zamieniaj `equalsIgnoreCase` na `equals` przy przenoszeniu.
- **Referencja zwrotna.** `Address` nie zna `Shipment`. Etykieta potrzebuje nazwiska odbiorcy, więc pierwsza linia zostaje w `Shipment`.

## Gotowe, gdy

- `StartTest` jest zielony.
- W `Shipment` nie ma pól `recipient...` poza nazwiskiem, a reguła „krajowa” występuje w kodzie raz.
- `Address` jest niezmienny.

## Rozwiązanie

`solution/`. `SolutionTest` ma dodatkowy test równości adresów (obiekt wartości). `DispatchDesk` dostaje przesyłkę jako `ShipmentView` z kontraktu, więc składa `Address` z getterów, a reguły zostawia adresowi.
