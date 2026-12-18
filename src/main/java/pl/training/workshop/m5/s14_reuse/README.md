# Moduł 5, scena s14. Współdzielenie implementacji a podtypowanie

**Technika:** Extract Class (w IntelliJ: Extract Delegate), Replace Inheritance with Delegation, Extract Interface · **Slajd:** 5. Dziedziczenie implementacji i podtypowanie; 5.7. Skutki zastąpienia dziedziczenia kompozycją
**Kod:** `start/LoyaltyAccount.java`, `start/CorporateAccount.java`, `start/LoyaltyReport.java` · **Test:** `scripts/warsztat.sh test m5/s14` (albo ⌃R w IntelliJ na `S14EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s14”

## Teoria

`extends` łączy dwa mechanizmy: dziedziczenie implementacji (podklasa dostaje kod bazy) i podtypowanie (obiekt podklasy można przekazać wszędzie tam, gdzie oczekiwana jest baza). Wspólny kod uzasadnia tylko pierwszy z nich, a do tego wystarczy współpracownik. Dziedziczenie ma sens dopiero wtedy, gdy klasy są wariantami jednego pojęcia.

Zasada podstawienia Liskov: podtyp musi dać się użyć w każdym programie napisanym dla nadtypu bez naruszenia jego poprawności. Kompilator sprawdza tylko sygnatury. Override, który rzuca `UnsupportedOperationException`, kompiluje się poprawnie, ale łamie kontrakt bazy i zmusza klientów do sprawdzania typu.

Przed zmianą hierarchii zadajemy więc dwa osobne pytania: czy klasy mają wspólny kod, i czy są wariantami jednego pojęcia. Wspólny kod trafia do współpracownika (kompozycja), a wspólny kontrakt do interfejsu.

## Sytuacja

`CorporateAccount extends LoyaltyAccount` tylko po to, żeby nie pisać drugi raz naliczania punktów (1 punkt za każde pełne 10.00). Firma zbiera punkty do rocznego rabatu i nie wymienia ich na bilety, więc odziedziczoną operację blokuje:

```java
@Override
public boolean redeemFreeTicket() {
    throw new UnsupportedOperationException("konto firmowe nie wymienia punktów na bilety");
}
```

Każdy klient `LoyaltyAccount` może dostać konto firmowe i wybuchnąć. `LoyaltyReport` przyjmuje `LoyaltyAccount`, choć potrzebuje tylko właściciela i liczby punktów.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s14 0 1` (0 = start).

1. **Extract Class dla arytmetyki punktów (`step1`).** Powstaje `PointsLedger` z polem `points`, `earn(...)` i `spend(int amount)`. `LoyaltyAccount` trzyma `ledger` i deleguje do niego, a wymiana na bilet to `ledger.spend(100)`.
   **Dlaczego:** kod, który chcieliśmy współdzielić, ma własną klasę i nie wie nic o darmowych biletach. Publiczne API konta się nie zmienia, więc reszta kodu też nie.
2. **Kompozycja i rola dla raportu (`step2`).** Powstaje interfejs `PointsHolder` z `owner()` i `points()`. `CorporateAccount` nie dziedziczy już po `LoyaltyAccount`: ma własny `PointsLedger` i implementuje `PointsHolder`. `LoyaltyReport.line` przyjmuje `PointsHolder`, a obie klasy kont są `final`.
   **Dlaczego:** wspólny kontrakt (właściciel i saldo) jest prawdziwy dla obu kont, więc tu podtypowanie jest uczciwe. Operacji, której nie da się wykonać, po prostu nie ma.

## Na co uważać

- `UnsupportedOperationException` w override to podręcznikowy sygnał złamanej zasady podstawienia.
- Klienci, którzy przyjmowali `LoyaltyAccount` i dostawali konto firmowe, przestaną się kompilować. To dobrze: każdego z nich trzeba przejrzeć.
- Wydzielony współpracownik nie powinien wiedzieć, kto go używa (żadnych `if (owner instanceof ...)`).
- Punkty liczone są z każdej płatności osobno i bez zaokrąglania w górę: 45.00 i 32.00 to 4 + 3 = 7 punktów, a 999.99 to 99 punktów.

## Testy

- `S14EquivalenceTest` - raport punktów dla klienta i firmy, także bez zakupów, jest identyczny w start i każdym kroku.
- `S14SolutionTest` - konto klienta wymienia 100 punktów na bilet; w kroku 1 konto firmowe nadal rzuca wyjątek przez typ bazowy; w rozwiązaniu `CorporateAccount` nie jest `LoyaltyAccount`, jest `PointsHolder` i nie ma `redeemFreeTicket`.

## Efekt

Implementację współdzieli `PointsLedger` (kompozycja), a kontrakt `PointsHolder` (interfejs). Dziedziczenia po klasie w tej scenie już nie ma, bo nie było potrzebne.
