# Moduł 5, scena s07. Collapse Hierarchy - sala IMAX

**Technika:** Collapse Hierarchy (przygotowanie: Replace Constructor with Factory Method) · **Slajd:** 5.6
**Kod:** `start/Hall.java`, `start/ImaxHall.java`, `start/HallCatalog.java` · **Test:** `scripts/warsztat.sh test m5/s07` (albo ⌃R w IntelliJ na `S07EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s07”

## Teoria

Collapse Hierarchy usuwa poziom hierarchii, który niczego już nie wnosi. Robimy to, gdy podklasa nie różni się od klasy bazowej ani kontraktem, ani zachowaniem, ani nie jest punktem rozszerzenia. Zostaje jedna klasa, a wiedza z usuwanego poziomu musi przejść do niej pod czytelną nazwą.

Przed usunięciem typu trzeba sprawdzić, czy nie jest markerem (np. `instanceof ImaxHall` w konfiguracji projektora), typem w konfiguracji, kontraktem kontenera DI albo usługą w `ServiceLoader`. Pusty typ bywa ważny właśnie przez to, że istnieje.

Usunięcie publicznej klasy łamie klientów spoza repozytorium, źródłowo i binarnie. W bibliotece taka klasa zostaje na jedno wydanie jako `@Deprecated(forRemoval = true)`.

## Sytuacja

`ImaxHall extends Hall` nie ma własnego stanu. Jej override'y tylko wołają `super`, a jedyna różnica to reguła w konstruktorze: VIP w dwóch ostatnich rzędach.

```java
public ImaxHall(String name, int rows, int seatsPerRow) {
    super(name, rows, seatsPerRow, rows - 1);
}
@Override
public String describe() {
    return super.describe();
}
```

Nikt nie sprawdza `instanceof ImaxHall`, a jedynym klientem jest `HallCatalog`. Czytelnik musi jednak otworzyć dwie klasy, żeby się przekonać, że druga nic nie zmienia.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s07 0 1` (0 = start).

1. **Usunięcie override'ów wołających tylko `super` (`step1`).** Z `ImaxHall` znikają `capacity()` i `describe()`. IntelliJ oznacza je inspekcją "Method is identical to its super method".
   **Dlaczego:** te metody niczego nie zmieniały. Zostaje jedna rzecz: reguła tworzenia sali.
2. **Reguła tworzenia do fabryki w `Hall` (`step2`).** `Hall` dostaje fabrykę `imax(name, rows, seatsPerRow)`, która tworzy zwykłą `Hall` z regułą `rows - 1`. `HallCatalog` woła `Hall.imax(...)`.
   **Dlaczego:** wiedza z konstruktora podklasy ma teraz nazwę w klasie, której używają klienci. `ImaxHall` nie ma już użyć.
3. **Safe Delete `ImaxHall` (`step3`).** Plik `ImaxHall.java` znika, a `Hall` staje się `final`.
   **Dlaczego:** zostaje nazwa `Hall`, której używają klienci. Automat Inline Superclass scaliłby w drugą stronę i zostawił nazwę podklasy, dlatego go tu nie używamy.

## Na co uważać

- Pusty typ bywa markerem, typem w konfiguracji albo kontraktem DI. Przed usunięciem szukaj też w konfiguracji, adnotacjach i `ServiceLoader`, nie tylko w kodzie Java.
- Usunięcie publicznej klasy łamie klientów źródłowo i binarnie.
- Inline Superclass w IntelliJ zachowuje nazwę podklasy. Sprawdź kierunek przed kliknięciem.
- "VIP w dwóch ostatnich rzędach": sala ma 14 rzędów, VIP zaczyna się od rzędu 13. Test sprawdza rzędy 12 i 13.

## Testy

- `S07EquivalenceTest` - opisy sal (zwykła, IMAX, nieznana) i reguła VIP w sali IMAX są identyczne w start i każdym kroku.
- `S07SolutionTest` - przed usunięciem `ImaxHall` nie ma własnych pól ani metod; w rozwiązaniu klasy `ImaxHall` nie ma, `Hall` jest `final`, a `Hall.imax(...)` zwraca obiekt klasy `Hall`.

## Efekt

Jedna finalna klasa `Hall` z nazwaną fabryką `imax(...)`. Rozróżnienie IMAX nie było kontraktem, tylko regułą tworzenia, i tak jest teraz zapisane.
