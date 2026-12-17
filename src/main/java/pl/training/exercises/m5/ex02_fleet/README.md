# Moduł 5, ćwiczenie 2. Flota, w której każdy pojazd jest trochę ciężarówką

**Techniki:** Push Down Method / Field, Extract Subclass, Collapse Hierarchy · **Slajdy:** 5.2, 5.4, 5.6
**Kod:** `start/` (`Vehicle`, `Truck`, `Van`, `FleetOffice`) · **Test:** `mvn test -Dtest=FleetTest` (albo ⌃R w IntelliJ na klasie `FleetTest`)

## Sytuacja

`FleetOffice` prowadzi rejestr pojazdów firmy: osobówek, aut elektrycznych, dostawczaków i ciężarówek. Dla każdego pojazdu podaje opis, koszt przejazdu, a dla ciężarówek także ładowność i obsługę naczepy. Reguły:

- osobówka i dostawczak: 0,45 zł/km, przegląd co 15 000 km; osobówka ma 5 miejsc, dostawczak 3;
- auto elektryczne: 0,12 zł/km, przegląd co 30 000 km, 20 zł za każdy postój na ładowanie, gdy trasa jest dłuższa niż zasięg;
- ciężarówka: 0,95 zł/km (z naczepą 1,25 zł/km), przegląd co 10 000 km, naczepa dodaje 12 000 kg ładowności.

Hierarchia klas nie odpowiada tym rodzajom:

- `Vehicle` ma pola `payloadKg` i `trailerAttached` oraz metody `attachTrailer()` i `maxLoadKg()`, które mają sens tylko dla ciężarówki. W osobówce `payloadKg` zawsze wynosi 0, a `attachTrailer()` rzuca `UnsupportedOperationException`;
- auto elektryczne nie ma swojej klasy. Rozpoznaje je flaga `electric`, a różnice są zapisane jako `if (electric)` w czterech metodach `Vehicle`. Pole `rangeKm` w pozostałych pojazdach jest puste (0);
- `Van` nie wnosi nic poza liczbą miejsc w konstruktorze. Jego dwie metody tylko wołają `super`.

```java
public String describe() {
    String text = plate + " " + model + ", miejsca: " + seats;
    if (electric) {
        text += ", EV zasieg " + rangeKm + " km";
    }
    if (payloadKg > 0) {                       // „czy to ciężarówka?” zgadywane po wartości pola
        text += ", ladownosc " + payloadKg + " kg";
        ...
```

W `FleetOffice` każde wywołanie metody ciężarówki jest poprzedzone `instanceof Truck`, choć metoda jest w `Vehicle`. Firma zamawia elektryczne dostawczaki, więc niedługo ktoś dopisze kolejny `if` z kolejną flagą.

## Zadanie

Ułóż hierarchię tak, żeby każda klasa obiecywała tylko to, co prawdziwe dla wszystkich jej obiektów. `Vehicle` nie wie nic o naczepach ani bateriach, ciężarówka i auto elektryczne są podklasami z własnym stanem, a pusty `Van` znika. Nie zmieniaj `FleetService`: to kontrakt, z którego korzystają testy.

## Kroki

Po każdym kroku uruchom `FleetTest`. Grupa `Start` ma być zielona.

1. **Extract Method (⌥⌘M) w `Vehicle.describe`:** wydziel środkową część opisu (fragment z `electric` i `payloadKg`) do `protected String details()`, tak żeby `describe` miało postać `plate + " " + model + ", miejsca: " + seats + details() + ", przeglad co " + serviceIntervalKm() + " km"`.
   **Dlaczego:** `describe` miesza wspólny szkielet opisu z danymi, które mają tylko niektóre pojazdy. `details()` to miejsce, które podklasa może nadpisać. Bez niego w następnym kroku nie da się przenieść pól ciężarówki w dół, bo `describe` w `Vehicle` wciąż by ich używało.

2. **Push Down Method / Field (⌃T → Push Members Down) dla ciężarówki.** W `Truck` nadpisz `details()` fragmentem z ładownością i naczepą, a z `Vehicle.details()` usuń warunek `payloadKg > 0`. Potem przenieś w dół `payloadKg`, `trailerAttached` i `maxLoadKg()`, a bazowe `attachTrailer()` (to z wyjątkiem) usuń. Pola w `Truck` zrób `private`, a `payloadKg` ustaw w konstruktorze. W `FleetOffice` kod przestanie się kompilować w dwóch miejscach. Zamień je na `if (vehicle instanceof Truck truck)` albo wyodrębnij `findTruck(plate)`, który zwraca `Truck`.
   **Dlaczego:** slajd 5.2 wymienia trzy sygnały i wszystkie tu są: `UnsupportedOperationException` w `Vehicle.attachTrailer`, pole puste w większości obiektów (`payloadKg == 0`) i wywołanie zawsze poprzedzone `instanceof`. Po przeniesieniu `Vehicle` przestaje obiecywać naczepę osobówce, a kompilator pokazuje każde miejsce, które naprawdę potrzebuje ciężarówki. Zniknie też zgadywanie „czy to ciężarówka” po wartości `payloadKg > 0`.

3. **Extract Subclass `ElectricCar` w czterech małych ruchach:**
   1. Dodaj w `Vehicle` metody fabrykujące `car(plate, model)` i `electricCar(plate, model, rangeKm)` i użyj ich w `FleetOffice` zamiast `new Vehicle(..., false, 0)` i `new Vehicle(..., true, rangeKm)`.
   2. Utwórz `ElectricCar extends Vehicle` z konstruktorem `super(plate, model, 5, true, rangeKm)` i zwracaj go z `electricCar(...)`. Zachowanie się nie zmienia, bo flaga nadal działa.
   3. Każdą gałąź `if (electric)` przenieś do nadpisania w `ElectricCar`: `serviceIntervalKm()`, `costPerKm()`, `details()` oraz `tripCost()`, które dodaje opłatę za ładowanie do `super.tripCost(distanceKm)`. Pole `rangeKm` przenieś do `ElectricCar`.
   4. Change Signature (⌘F6) na konstruktorze `Vehicle`: usuń parametry `electric` i `rangeKm`.

   **Dlaczego:** slajd 5.4: najpierw schowaj tworzenie za fabrykami, potem dodaj podklasę, przenieś w dół zachowanie i stan, a na końcu usuń flagę. Dzięki fabrykom w kroku 3.4 zmieniasz konstruktor tylko w kilku miejscach w `Vehicle`, a nie u każdego klienta. Podklasa jest tu właściwa, bo rodzaj napędu nie zmienia się przez całe życie auta. Gdyby się zmieniał, lepszy byłby Stan (6.7). Zapamiętaj też ostrzeżenie: gdy dojdą elektryczne dostawczaki i ciężarówki, napęd stanie się drugą, niezależną cechą. Wtedy zamiast `ElectricVan` i `ElectricTruck` lepiej wydzielić napęd jako osobny obiekt (kompozycja).

4. **Collapse Hierarchy dla `Van`.** Usuń metody `costPerKm()` i `describe()` z `Van`, bo tylko wołają `super`. Dodaj `Vehicle.van(plate, model)`, które zwraca `new Vehicle(plate, model, 3)`, i użyj go w `FleetOffice`. Sprawdź Find Usages (⌥F7), że nikt nie używa `Van` w `instanceof`, a potem usuń klasę (⌘⌦ Safe Delete).
   **Dlaczego:** slajd 5.6: podklasa bez stanu i zachowania, z metodami wołającymi tylko `super`, to poziom, który niczego nie wnosi. Jedyna prawdziwa różnica, 3 miejsca zamiast 5, mieści się w nazwanej fabryce. Sprawdzenie użyć jest konieczne, bo pusta klasa bywa znacznikiem dla `instanceof` albo konfiguracji. Tu nim nie jest.

5. **Porządki.**
   - `Vehicle` oznacz jako `sealed ... permits ElectricCar, Truck`, a podklasy jako `final`.
   - `describe()` w `Vehicle` oznacz jako `final`, a nadpisania jako `@Override`.
   - Dodaj fabrykę `Vehicle.truck(...)`, żeby wszystkie rodzaje tworzyło się tak samo. Konstruktory mogą wtedy być pakietowe.
   - Nazwij liczby (⌥⌘C): stawki, interwały przeglądów, `TRAILER_PAYLOAD_KG`, `CHARGING_STOP_FEE`, liczby miejsc.

   **Dlaczego:** `sealed` zapisuje w kodzie, jakie rodzaje pojazdów istnieją, a `final` na `describe()` pilnuje, że szkielet opisu jest wspólny i podklasy zmieniają tylko `details()`. Test `describesEachKindOfVehicle` sprawdza opis każdego rodzaju przez ten sam interfejs.

## Gotowe, gdy

- `FleetTest` jest zielony (grupy `Start` i `Solution`).
- W `Vehicle` nie ma pól `electric`, `rangeKm`, `payloadKg`, `trailerAttached` ani metod `attachTrailer`, `maxLoadKg`.
- W kodzie nie ma `UnsupportedOperationException` ani żadnego `if (electric)`.
- Klasy `Van` nie ma, a dostawczak powstaje przez `Vehicle.van(...)`.
- `FleetOffice` woła metody ciężarówki na zmiennej typu `Truck`.

## Rozwiązanie

`solution/Vehicle.java`, `solution/ElectricCar.java`, `solution/Truck.java`, `solution/FleetOffice.java`. Zwróć uwagę, że jedno `instanceof` w `FleetOffice` zostało celowo. Tylko ciężarówka ma naczepę, a kontrakt pozwala zapytać o nią dowolny pojazd, więc to jest jedyne miejsce, które musi rozpoznać rodzaj.
