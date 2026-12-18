# Moduł 7, scena s09. Remove Double Negative - wstęp do strefy VIP

**Technika:** Remove Double Negative: pozytywny predykat, migracja użyć, odwrócenie delegacji, Safe Delete · **Slajd:** 7.9
**Kod:** `start/LoungeAccess.java`, `start/Customer.java`, `start/Voucher.java` · **Test:** `scripts/warsztat.sh test m7/s09` (albo ⌃R w IntelliJ na `S09EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s09”

## Teoria

Każde zaprzeczenie w warunku to dodatkowa operacja w głowie czytelnika. Gdy zaprzeczamy nazwie, która sama jest przecząca (`!customer.notVip()`), operacje są dwie, a w warunku złożonym z kilku takich wyrażeń łatwo o pomyłkę, także w przeglądzie kodu. Dlatego pojęcia nazywa się twierdząco (`vip`, `isExpired`), a zaprzeczenie zapisuje w miejscu użycia, gdzie jest widoczne. Wyjątek: pojęcia, które w języku domeny są przeczące (np. "faktura nieopłacona").

Para metod `isExpired` i `isNotExpired` to dwie definicje tej samej reguły. Jedna powinna wynikać z drugiej albo zniknąć. Bezpieczna kolejność: dodaj nazwę twierdzącą jako dokładne zaprzeczenie starej, przenoś użycia po jednym, potem odwróć delegację i usuń starą nazwę (Safe Delete).

Najbardziej ryzykowny jest ostatni ruch, gdy przeczącą nazwę ma pole. Zmiana nazwy pola bez odwrócenia przechowywanej wartości przechodzi kompilację i odwraca znaczenie danych w całym systemie. Jeśli pole trafia do bazy albo JSON-a, jest to zmiana formatu danych i wymaga migracji.

## Sytuacja

`LoungeAccess` decyduje, kto wchodzi do strefy VIP:

```java
if (!customer.notVip()) {
    return true;
}
...
if (!voucher.isNotExpired(today)) {
    return false;
}
```

`Customer` ma komponent `notVip`, a `Voucher` predykat `isNotExpired`. Reguła, której nie wolno zmienić: VIP wchodzi zawsze, zwykły klient tylko z ważnym voucherem, a voucher jest ważny także w dniu `validUntil`.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s09 0 1` (0 = start).

1. **Pozytywne predykaty delegujące (`step1`).** `Customer.vip()` zwraca `!notVip`, `Voucher.isExpired(today)` zwraca `!isNotExpired(today)`. `LoungeAccess` bez zmian.
   **Dlaczego:** nowe nazwy są dokładnym dopełnieniem starych z definicji, także na granicy. Nic jeszcze nie migrujemy.
2. **Migracja użyć po jednym (`step2`).** `!customer.notVip()` staje się `customer.vip()`, a `!voucher.isNotExpired(today)` staje się `voucher.isExpired(today)`, także w `badge()`.
   **Dlaczego:** każda podmiana to osobny, sprawdzony test. Stare nazwy jeszcze istnieją, więc nic się nie psuje u innych klientów.
3. **Odwrócenie delegacji (`step3`).** Komponent rekordu zmienia nazwę na `vip` (i znaczenie argumentu konstruktora), `isExpired` dostaje własną implementację `today.isAfter(validUntil)`, a `isNotExpired` znika.
   **Dlaczego:** zostaje jedna, twierdząca definicja każdej reguły. Wszystkie miejsca tworzenia `Customer` muszą odwrócić wartość w tym samym ruchu (w scenie: adapter w teście).

## Na co uważać

- Pozytywna wersja reguły napisana od nowa zamiast jako zaprzeczenie starej: `!today.isBefore(validUntil)` przesuwa granicę o jeden dzień.
- Zmiana nazwy `notVip` na `vip` bez odwrócenia wartości u wszystkich tworzących obiekt: kompiluje się, a każdy klient zamienia się w VIP-a i odwrotnie.
- `Boolean` zamiast `boolean`: przed odwróceniem trzeba ustalić, co znaczy `null`.
- Pole zapisywane w bazie albo JSON: zmiana nazwy i znaczenia to migracja danych z okresem przejściowym (moduł 8).

## Testy

- `S09EquivalenceTest` - start i trzy kroki dają tę samą decyzję i plakietkę dla: VIP bez vouchera, VIP z przeterminowanym voucherem, zwykły klient bez vouchera, voucher ważny do dziś włącznie i voucher, który wygasł wczoraj. Wejście jest opisane "po staremu" (`notVip`), a adapter kroku 3 świadomie odwraca wartość przy budowie rekordu.

## Efekt

W `step3` warunki czyta się wprost: `customer.vip()`, `voucher.isExpired(today)`. Każda reguła ma jedną, twierdzącą definicję. Cena ruchu jest jawna: zmieniło się znaczenie argumentu konstruktora `Customer`, co w systemie z zapisem danych wymagałoby migracji.
