# m4/ex02 – Koszt paczki: formuła w jednym wyrażeniu i dwa odczyty zegara

**Do sceny:** m4/s02 · **Slajdy:** 4.2
**Technika:** wyodrębnienie zmiennej / Extract Variable, wyodrębnienie stałej / Extract Constant
**Kod:** `start/ParcelCostCalculator.java` · kontrakt (nie zmieniaj): `ParcelPricing`, `Parcel`, `DeliveryAddress`, `ParcelQuote`, konstruktor `ParcelCostCalculator(Clock)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex02_parcel_cost.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Kurier liczy koszt paczki od większej z dwóch wag: rzeczywistej i gabarytowej (objętość w cm³ / 5000). Do tego opłata stała i dopłata za miejscowość oddaloną. Paczki zamówione przed 15:00 kurier odbiera tego samego dnia.

Kurier zapowiada zmianę stawki za kilogram i godziny odbioru. W `quote` są dwie linie formuły z pięcioma literałami i warunek z ochroną przed `null`. Nie widać, która liczba jest stawką.

## Zadanie

Nazwij części formuły zmiennymi `final`, a liczby stałymi nazwanymi według roli. Wynik wyceny ma zostać taki sam. Odczyt zegara zostaw na razie bez zmian (patrz krok 4).

## Kroki

1. **Zmienne formuły.** ⌥⌘V na objętości, wadze gabarytowej, wadze do rozliczenia (`billableWeight`) i dopłacie.
   **Dlaczego:** każda część dostaje nazwę z cennika kuriera, a wartości pośrednie widać w debugerze.
2. **Dopłata za oddalenie.** ⌥⌘V na **całym** wyrażeniu `parcel.address() != null && parcel.address().isRemote()`.
   **Dlaczego:** `&&` chroni przed `null` tylko wtedy, gdy obie części są w jednym wyrażeniu (slajd „Moment i liczba obliczeń”).
3. **Stałe.** ⌥⌘C dla `5000`, `1.80`, `9.99`, `15.00` i godziny `15:00`. Nazwy według roli, np. `VOLUMETRIC_DIVISOR`, `PICKUP_CUTOFF`.
   **Dlaczego:** nazwa mówi, którą decyzję kuriera zapisuje liczba. Zastanów się, czy stawki zmieniane przez kuriera bez wydania nie powinny trafić do konfiguracji.
4. **Decyzja: jeden odczyt zegara.** `LocalTime.now(clock)` i `LocalDate.now(clock)` to dwa odczyty. Kusi wyodrębnienie jednej zmiennej `now`. Zrób to **osobnym commitem** i zmień oczekiwanie w teście: nadpisz `readsClockOnce()` w `StartTest` na `true`.
   **Dlaczego:** to nie refaktoryzacja. Na przełomie doby dwa odczyty dają godzinę z dnia D i datę z dnia D+1, czyli odbiór pojutrze. Jeden odczyt daje jutro. Zmiana jest pożądana, ale zmienia wynik (slajd 4.2: „wymaga osobnej decyzji”).

## Na co uważać

- **Odczyt przed ochroną.** `boolean remote = parcel.address().isRemote();` nad warunkiem rzuca NPE dla automatu paczkowego. Łapie to `parcelLockerHasNoAddress` (sprawdzone na kopii rozwiązania).
- **Dwa odczyty zegara.** `midnightBetweenTwoClockReads` pokazuje różnicę na zegarze, który przy każdym odczycie podaje kolejną chwilę. Jeśli test zrobi się czerwony po kroku 1–3, to znaczy, że niechcący połączyłeś odczyty. Wróć albo podejmij decyzję z kroku 4.
- **Postać literału.** Stała `new BigDecimal("1.80")`, nie `new BigDecimal(1.8)`. Testy porównują kwoty ze skalą, ale tej pomyłki tu nie złapią: koszt jest na końcu zaokrąglany do groszy, co ukrywa różnicę na 17. miejscu po przecinku. Pilnujesz tego sam (przykład, w którym różnica zmienia kwotę: scena m4/s10).

## Gotowe, gdy

- `StartTest` jest zielony (z `readsClockOnce()` zgodnym z Twoją decyzją).
- W `quote` nie ma literałów liczbowych poza `2` (skala zaokrąglenia wagi i kwoty) i `1` (dzień).
- Każda zmienna pośrednia jest `final` i ma nazwę z dziedziny kuriera.

## Rozwiązanie

`solution/ParcelCostCalculator.java`. `SolutionTest` nadpisuje `readsClockOnce()` i ma dodatkowy test `clockIsReadOnce`: rozwiązanie świadomie czyta zegar raz. Zwróć uwagę, że `LocalDateTime now` daje godzinę i datę z tej samej chwili, więc problem przełomu doby znika.
