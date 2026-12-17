# Moduł 4, ćwiczenie 2. Parking, który liczy za bilet

**Techniki:** Move Method, Move Field, Extract Class · **Slajdy:** 4.5, 4.6, 9.2
**Kod:** `start/ParkingLot.java`, `start/Ticket.java`, `start/Vehicle.java` · **Test:** `mvn test -Dtest=ParkingTest` (albo ⌃R w IntelliJ na klasie `ParkingTest`)

## Sytuacja

`ParkingLot` obsługuje wjazd, wyjazd z paragonem i tablicę przy wjeździe. Działa poprawnie, ale wiedza leży nie tam, gdzie dane:

- `calculateFee(Ticket, LocalDateTime)` nie używa niczego z parkingu. Czyta tylko czas wjazdu, pojazd i napęd z biletu. To zazdrość o dane (Feature Envy).
- `hourlyRate(Vehicle, boolean)` i `describeVehicle(Ticket)` pytają wyłącznie o pojazd, a mieszkają w parkingu.
- Pole `electric` trzyma `Ticket`, choć opisuje pojazd. Bilet nigdy go nie używa. Pole istnieje tylko po to, żeby `ParkingLot` mógł je przekazać do reguł pojazdu.
- Siedem z dziesięciu pól `ParkingLot` to adres (`street`, `postalCode`, `city`) i firma zarządzająca (`operatorName`, `operatorTaxId`, `operatorPhone`). Adres jest sklejany tak samo w `exit` i w `sign`.

```java
BigDecimal calculateFee(Ticket ticket, LocalDateTime exitTime) {
    ...
    long minutes = Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
    ...
    BigDecimal rate = hourlyRate(ticket.getVehicle(), ticket.isElectric());
```

Miasto chce zmienić tablicę informacyjną i dodać nowy typ pojazdu. Dziś obie zmiany trafiają do tej samej klasy `ParkingLot`, choć nie mają ze sobą nic wspólnego.

## Zadanie

Przenieś zachowanie tam, gdzie są dane: opłata do biletu, stawka i opis do pojazdu, a adres i operator do własnych klas. `ParkingLot` ma zostać koordynatorem: pilnuje miejsc i biletów, a liczenie zleca innym. Paragon i tablica mają pozostać identyczne co do znaku. Nie zmieniaj `ParkingDesk` ani publicznego konstruktora `ParkingLot` z ośmioma parametrami: z nich korzystają testy. Możesz dodać drugi konstruktor.

## Kroki

Po każdym kroku uruchom `ParkingTest`. Grupa `Start` ma być zielona.

1. **Move Method (F6) `hourlyRate(Vehicle, boolean)` do `Vehicle`** razem ze stałymi stawek i `ELECTRIC_FACTOR` (F6 na stałej). Ustaw kursor na nazwie metody, naciśnij F6 i jako cel wybierz parametr `vehicle`. Po przeniesieniu `calculateFee` woła `ticket.getVehicle().hourlyRate(ticket.isElectric())`.
   **Dlaczego:** stawka zależy tylko od typu pojazdu, więc należy do pojazdu. Zaczynamy od niej, bo `calculateFee` ją woła: gdyby została w `ParkingLot`, przeniesiona w kroku 2 opłata musiałaby dostać parking jako parametr. Zobacz też, jaki parametr został: `electric`. Pojazd dostaje z zewnątrz informację o samym sobie. To sygnał, że pole leży w złej klasie (krok 3).

2. **Move Method (F6) `calculateFee` do `Ticket`.** Jako cel wybierz parametr `ticket` i nazwij metodę `feeAt(LocalDateTime exitTime)`. Stałe `GRACE_MINUTES`, `MINUTES_PER_DAY` i `MAX_PAID_HOURS_PER_DAY` przenieś do `Ticket` (F6 na stałej).
   **Dlaczego:** metoda nie używa żadnego pola parkingu. Wszystko, czego potrzebuje, ma bilet. Po przeniesieniu `ParkingLot.exit` mówi biletowi „policz opłatę” (`ticket.feeAt(at)`), zamiast wyciągać z niego dane i liczyć za niego (slajd 9.2, Tell, Don't Ask).

3. **Move Field `electric` z `Ticket` do `Vehicle`.** IntelliJ nie przenosi pól instancji, więc zrób to ręcznie, w kolejności ze slajdu 4.5:
   1. Odczyty pola w `Ticket` zamień na `isElectric()` (pole ukryte za metodą).
   2. Dodaj do `Vehicle` pole `electric` i parametr konstruktora. W `ParkingLot.enter` przekaż `electric` do `new Vehicle(...)`. Teraz `Ticket.isElectric()` ma zwracać `vehicle.isElectric()`.
   3. Usuń pole i parametr konstruktora z `Ticket` (⌘F6 Change Signature). W `Vehicle.hourlyRate` użyj pola zamiast parametru, a parametr usuń (⌘F6). Wywołanie w `feeAt` ma postać `vehicle.hourlyRate()`.
   4. Usuń `Ticket.isElectric()` (⌘⌦ Safe Delete), gdy nikt go już nie woła.

   **Dlaczego:** każda dana ma jednego właściciela. Napęd jest cechą pojazdu, a nie biletu. Pojazd powstaje w `enter` razem z biletem, więc to czysta refaktoryzacja. Nie zostawiaj dwóch zapisywalnych kopii „na chwilę”, bo się rozjadą.

4. **Move Method (F6) `describeVehicle` do `Vehicle` jako `description()`.**
   **Dlaczego:** po kroku 3 metoda czyta już tylko pojazd: tablicę, typ i napęd. To ta sama zazdrość o dane co w krokach 1 i 2, tylko mniejsza.

5. **Extract Method (⌥⌘M) i Move Method (F6) dla części paragonu o bilecie.** Linie od `Bilet:` do `Oplata:` wyodrębnij do `receiptAt(Ticket, LocalDateTime)` i przenieś do `Ticket`. Wspólne `Duration.between(...)` wyodrębnij w `Ticket` do `minutesUntil(LocalDateTime)`. Sprawdzenie, czy tablica już stoi na parkingu, przenieś do `Ticket.isFor(String plate)`.
   **Dlaczego:** po tym kroku `ParkingLot` nie woła już `getEntryTime()`, `getNumber()` ani `getVehicle()`. Gettery, których nikt nie potrzebuje, usuń (⌘⌦). Mniej getterów oznacza, że mniej klas zna wnętrze biletu. Uważaj na kolejność w `exit`: paragon liczy opłatę, a ta może rzucić wyjątek, więc `receiptAt` wołaj przed `tickets.remove`. Test `exitBeforeEntryIsRejectedAndTicketStaysValid` pilnuje, żeby bilet nie przepadł po błędnej godzinie wyjazdu.

6. **Extract Class `Address` (street, postalCode, city).** Użyj ⌃T → Extract Delegate albo zrób to ręcznie: utwórz rekord `Address`, zamień trzy pola na jedno `address`, a w publicznym konstruktorze utwórz `new Address(street, postalCode, city)`. Zaraz potem przenieś zachowanie: metoda `Address.line()` zwraca `"ul. Dluga 5, 00-001 Warszawa"`, a `exit` i `sign` z niej korzystają.
   **Dlaczego:** adres zmienia się z własnego powodu, np. nowego formatu tablicy, i dziś jest sklejany w dwóch miejscach. Jeśli przeniesiesz same pola, a sklejanie zostawisz w `ParkingLot`, powstanie klasa-worek z samymi getterami (slajd 4.6).

7. **Extract Class `Operator` (name, taxId, phone)** w ten sam sposób, razem z metodami `nameWithTaxId()` (paragon) i `nameWithPhone()` (tablica).
   **Dlaczego:** dane firmy zarządzającej to druga spójna grupa. `ParkingLot` zostaje fasadą: stary konstruktor z ośmioma parametrami działa dalej, więc klienci niczego nie zauważają. Możesz dodać drugi konstruktor `ParkingLot(String name, Address address, Operator operator, int capacity)`.

## Gotowe, gdy

- `ParkingTest` jest zielony (grupy `Start` i `Solution`).
- `ParkingLot` nie ma metod, które czytają tylko dane biletu albo pojazdu. Nie liczy opłaty ani stawki.
- `ParkingLot` ma najwyżej sześć pól. Nie ma wśród nich `street`, `postalCode`, `city` ani `operator...`.
- `Ticket` nie ma pola `electric`. Napęd jest polem `Vehicle`, a `hourlyRate()` nie ma parametrów.
- Adres i dane operatora są sklejane w jednym miejscu, w `Address` i `Operator`.

## Rozwiązanie

`solution/ParkingLot.java`, `Ticket.java`, `Vehicle.java`, `Address.java`, `Operator.java`. Zwróć uwagę, że `ParkingLot` wciąż pilnuje liczby miejsc i powtórzeń tablicy: to koordynacja wielu biletów, więc zostaje w parkingu. Do biletu i pojazdu poszło tylko to, co dotyczy jednego obiektu.
