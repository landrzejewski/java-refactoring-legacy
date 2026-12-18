# m7/s09 – `!coupon.isNotExpired(today)`: usunięcie podwójnego zaprzeczenia

**Slajdy:** 7.9 (Zaprzeczenia w nazwach i warunkach · Usunięcie podwójnego zaprzeczenia (Remove Double Negative) · Odwracanie znaczenia bez błędów)
**Technika:** Remove Double Negative; Rename Method i Safe Delete (Fowler), prawa De Morgana
**Kod:** `start/CouponEligibility.java`, `start/Coupon.java`, `start/Customer.java` · kontrakt (nie zmieniaj): konstruktory `Customer(String, boolean notActive, Boolean notBlocked)`, `Coupon(String, LocalDate)`, `CouponEligibility()`, metody `canUse`, `shouldSendExpiryNotice`, `suspend`, `toLegacyJson`
**Test:** `scripts/warsztat.sh test m7/s09` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Każde `!` to dodatkowa operacja w głowie czytelnika. Przy `!user.isNotActive()` są dwie, a w warunku z trzema takimi wyrażeniami łatwo pomylić się także na przeglądzie kodu. Dlatego pojęcia nazywa się twierdząco (`isActive`, `isExpired`), a zaprzeczenie pisze w miejscu użycia, gdzie jest widoczne. Wyjątek to pojęcia, które w języku dziedziny są przeczące, np. faktura „nieopłacona”. Nazwa w kodzie ma wtedy odpowiadać nazwie używanej przez ludzi.

Para `isExpired`/`isNotExpired` z dwiema implementacjami to dwie definicje jednej reguły, które z czasem się rozjadą. Jedna ma być zdefiniowana przez drugą albo usunięta.

Cztery kroki ze slajdu:

1. dodaj nazwę twierdzącą jako zaprzeczenie starej;
2. przełączaj wywołania po jednym;
3. przenieś implementację i usuń starą metodę;
4. zmień nazwę pola razem z odwróceniem przechowywanej wartości.

Kroki 1–3 nie zmieniają zachowania i każdy z nich sprawdzą testy. Krok 4 dotyka każdego miejsca zapisu i odczytu pola.

## Sytuacja

```java
if (!customer.isNotActive() && coupon.isNotExpired(today)) {
    return customer.notBlocked() == null || customer.notBlocked();
}
...
return !customer.isNotActive() && !coupon.isNotExpired(today);   // „wyślij: Twój kupon wygasł”
```

Żeby odpowiedzieć na pytanie „komu wysyłamy wiadomość?”, trzeba w głowie odwrócić cztery zaprzeczenia. Dział marketingu prosi o nową regułę „przypomnij 3 dni przed wygaśnięciem”. Dopisanie jej do tych warunków to proszenie się o pomyłkę.

## Kroki

0. **Przeczytaj `DoubleNegativeContractTest`.** Najważniejsze są tam granica ważności (kupon ważny w dniu `validUntil`), tabela czterech kombinacji, `notBlocked == null` i dokładny JSON. W tej scenie nie ma hooków, bo żaden krok nie zmienia zachowania.
1. **Nazwa twierdząca przez starą (`step1`).** `Coupon.isExpired(day)` zwraca `!isNotExpired(day)`.
   **Dlaczego:** nowa metoda od początku jest dokładnym zaprzeczeniem starej, także na granicy, bo nie ma własnej implementacji. Reguła ma nadal jedną definicję.
2. **Wywołania po jednym (`step2`).** `coupon.isNotExpired(today)` zamienia się w `!coupon.isExpired(today)`, a `!coupon.isNotExpired(today)` w `coupon.isExpired(today)`.
   **Dlaczego:** każde wywołanie to mechaniczna zamiana, którą można sprawdzić testem. W projekcie to dwa osobne commity (dwa miejsca użycia).
3. **Implementacja w nazwie twierdzącej, Safe Delete starej (`step3`).** `isExpired(day)` zwraca `day.isAfter(validUntil)`, a `isNotExpired` znika.
   **Dlaczego:** dopiero teraz reguła jest zapisana wprost, bez zaprzeczenia. Safe Delete potwierdza, że nikt już nie woła starej metody.
4. **Pole `notActive` → `active` razem z odwróceniem (`step4`).** Konstruktor zapisuje `active = !notActive`, a `suspend`/`reactivate` ustawiają odwrócone wartości. `toLegacyJson` emituje `"notActive":` + `!active`, a `isNotActive()` zostaje zastąpione przez `isActive()`.
   **Dlaczego:** nazwa pola, getter i każde miejsce zapisu zmieniają się w jednym kroku, inaczej przez chwilę ta sama wartość znaczyłaby dwie przeciwne rzeczy. Na granicy z CRM (parametr konstruktora, klucz JSON) nic się nie zmienia, bo to format danych.

## Na co uważać

- **Granica przy odwracaniu.** Jeśli `isNotExpired(d)` to `!d.isAfter(validUntil)`, dokładnym zaprzeczeniem jest `d.isAfter(validUntil)`. Naiwny ruch `!d.isBefore(validUntil)` sprawia, że kupon wygasa w swoim ostatnim dniu. Wyłapią to testy `couponUsableOnLastDay` i `expiryNoticeStartsDayAfter`.
- **Zmiana nazwy pola bez odwrócenia wartości się kompiluje.** IDE zmieni `notActive` na `active` w całej klasie, ale `this.active = notActive` odwróci znaczenie danych. Wyłapie to tabela `eligibilityForEveryCombination`. Odwrócenie zrobione w konstruktorze, ale zapomniane w `suspend()`, wyłapie `suspendedCustomerIsNotEligible`.
- **`!` na `Boolean` równym `null` rzuca `NullPointerException`.** `notBlocked == null` znaczy „nigdy nie sprawdzano” i jest traktowane jak „dozwolony”. Naiwne `isBlocked() { return !notBlocked; }` wyłapie `neverCheckedCustomerIsAllowed`. Dlatego w tej scenie `notBlocked` zostaje. Zanim się je odwróci, właściciel reguły musi zdecydować, co znaczy brak wartości.
- **Pole zapisywane w JSON lub bazie to format danych.** Zmiana klucza na `"active"` to nie refaktoryzacja, tylko migracja według schematu rozszerz i zwęź (slajd 8.6). Wyłapie ją `legacyJsonKeepsNotActive`.
- **Zaprzeczenie domenowe zostaje.** „Faktura nieopłacona” (`isUnpaid`) to termin ze słownika księgowości, a nie podwójne zaprzeczenie. W ćwiczeniu taka metoda zostaje.

## Testy

- `DoubleNegativeContractTest` (abstrakcyjny) sprawdza:
  - granicę ważności z obu stron (`canUse` i `shouldSendExpiryNotice`);
  - tabelę `@ParameterizedTest` czterech kombinacji aktywny/przeterminowany;
  - `notBlocked` równe `null`, `false` i `true`;
  - zawieszenie klienta;
  - dokładny JSON.
- Podklasy składają `CouponCase` z klas swojego wariantu. Wszystkie testy przechodzą bez hooków dla start i każdego kroku, bo usunięcie zaprzeczeń nie zmienia zachowania.

## Efekt

```java
if (customer.isActive() && !coupon.isExpired(today)) { ... }
return customer.isActive() && coupon.isExpired(today);
```

Każde `!` jest teraz widoczne w miejscu, w którym wynika z reguły. Nowa reguła „przypomnij 3 dni przed wygaśnięciem” to np. `!coupon.isExpired(today) && coupon.isExpired(today.plusDays(3))` (kupon dziś jeszcze ważny, a za trzy dni już nie), czytana wprost, bez odwracania niczego w głowie.

## Pytanie kontrolne

Dlaczego zmianę nazwy pola `notActive` na `active` trzeba zrobić razem z odwróceniem wartości, a zmianę klucza w JSON już nie w tym samym kroku?
