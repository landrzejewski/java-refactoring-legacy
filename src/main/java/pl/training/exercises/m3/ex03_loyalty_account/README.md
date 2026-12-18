# m3/ex03 – Konto lojalnościowe przez settery i raport z flagą

**Do sceny:** m3/s03 · **Slajdy:** 3.3 (Rodzaje spójności · Rodzaje sprzężenia · Hermetyzacja i niezmienniki obiektu)
**Technika:** Move Function i Remove Setting Method (Fowler), czyli Tell, Don't Ask (operacja w obiekcie zamiast settera), Remove Flag Argument (Fowler)
**Kod:** `start/LoyaltyAccount.java`, `start/CheckoutRedemption.java`, `start/HotlineVoucher.java`, `start/LoyaltyReport.java` · kontrakt (nie zmieniaj): `Loyalty`, `NotEnoughPoints`, konstruktor `LoyaltyProgram()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex03_loyalty_account.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Punkty lojalnościowe wymieniają dwa kanały: kasa (rabat) i infolinia (bon). Oba robią to samo:

```java
if (account.getPoints() < points) throw new NotEnoughPoints(...);      // kasa
account.setPoints(account.getPoints() - points);

int left = account.getPoints() - points; if (left < 0) throw ...;     // infolinia
account.setPoints(left);
```

Reguła „saldo nie spada poniżej zera” jest zapisana u klientów, dwa razy i w dwóch postaciach. Trzeci kanał, aplikacja mobilna, może ją pominąć.

Raport ma metodę `print(accounts, boolean asCsv)`. To sprzężenie przez sterowanie (wywołujący decyduje, którą gałąź wykona metoda) i spójność logiczna (dwa różne raporty w jednej metodzie).

## Zadanie

1. Przenieś regułę wymiany do konta.
2. Rozdziel raport na dwie operacje bez flagi.

Zachowanie, komunikaty i formaty zostają.

## Kroki

1. **Dodaj `LoyaltyAccount.redeem(points)`** z regułą salda i wyjątkiem `NotEnoughPoints`.
   **Dlaczego:** obiekt sam pilnuje niezmiennika. Klient mówi, co zrobić, zamiast pytać o saldo i decydować za obiekt.
2. **Przełącz kasę, potem infolinię na `redeem`.** Po każdym przełączeniu uruchom testy.
3. **Usuń `setPoints`.**
   **Dlaczego:** dopóki setter istnieje, nowy kanał może ominąć regułę.
4. **Remove Flag Argument.** Zamiast `print(accounts, asCsv)` napisz `asText(accounts)` i `asCsv(accounts)`, a potem usuń starą metodę.
   **Dlaczego:** każda metoda ma jedno zadanie, a wywołanie mówi, czego chce. Nowy format (np. JSON) to nowa metoda, a nie trzecia wartość flagi.
5. **Ustaw hook `remainingSmells()` w `StartTest` na pusty zbiór.**

## Na co uważać

- **Granica salda.** Wymiana całego salda jest dozwolona (`wholeBalance`). Przy przenoszeniu łatwo napisać `>=` zamiast `>`.
- **Stan bez zmian po odmowie.** Sprawdzenie musi poprzedzać odjęcie (test `notEnoughPoints`).
- **Rozdzielenie flagi.** CSV ma nagłówek także przy pustej liście, a pusty raport tekstowy jest pustym napisem. Te przypadki brzegowe kryją się w warunkach na `asCsv` i `isEmpty()` (test `csvReport`).

## Gotowe, gdy

- `StartTest` jest zielony z pustym `remainingSmells()`.
- Nikt poza `LoyaltyAccount` nie zmienia salda, a żadna metoda raportu nie przyjmuje flagi.

## Rozwiązanie

`solution/LoyaltyAccount.java` (`redeem`) i `solution/LoyaltyReport.java` (`asText`, `asCsv`). Kanały wymiany mają po jednej linii logiki.
