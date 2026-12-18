# Typ wspólny Money

**Kod:** `Money.java` · **Odpowiedniki:** `csharp/src/Training.Workshop/Shared/Money.cs`, `typescript/src/workshop/shared/Money.ts`

## Rola w warsztacie

`Money` to kwota w złotych, z której korzysta większość scen. Jest gotowym typem docelowym: sceny go używają, ale żadna go nie refaktoryzuje. Dzięki temu wynik sceny nie zależy od tego, jak liczy się grosze, i różne sceny dają spójne kwoty, np. 80.00 za dwa bilety IMAX po 40.00.

Nie zmieniaj tej klasy przy pracy nad sceną. Korzystają z niej wszystkie moduły, a zmiana zaokrąglenia albo formatu `toString` zmieni oczekiwane wyniki w wielu testach naraz.

## Teoria: obiekt wartości zamiast double

Stary `CinemaManager` liczy pieniądze na `double`. Liczba zmiennoprzecinkowa nie zapisuje dokładnie wielu ułamków dziesiętnych (np. 0.1), więc po kilku działaniach wynik odbiega o ułamki grosza. Dlatego kod legacy co chwilę woła `Math.round(x * 100) / 100.0` i formatuje kwoty ręcznie.

`Money` to obiekt wartości (Value Object):

- jest niezmienny: `plus`, `minus`, `times`, `percent` i `max` zwracają nową kwotę;
- dwie kwoty o tej samej wartości są równe (`equals` rekordu), więc asercje porównują je wprost;
- zaokrąglenie dzieje się w jednym miejscu, w konstruktorze: skala 2, `HALF_UP`.

To ostatnie ma znaczenie dla równości. `BigDecimal.equals` porównuje także skalę, więc `80.0` i `80.00` to dla niego różne liczby. Konstruktor sprowadza każdą kwotę do dwóch miejsc po przecinku i dlatego `Money.of("80")` jest równe `Money.of("80.00")`.

## Na co uważać

- Twórz kwoty z tekstu (`Money.of("40.00")`) albo z pełnych złotych (`Money.of(25)`). Tekst nie wnosi błędu reprezentacji binarnej.
- `percent(50)` zaokrągla wynik do groszy `HALF_UP`, np. 50% z 0.05 to 0.03.
- `max` zwraca `this`, gdy kwoty są równe. Typowe użycie: `refund.max(Money.ZERO)`, czyli „zwrot nie może być ujemny”.
- `toString` zawsze daje kropkę i dwa miejsca po przecinku („80.00”). Ten tekst trafia do maili i raportów w scenach, więc jest częścią obserwowalnego zachowania.

## Gdzie go zobaczysz

- m2/s01 i m2/s02: kwoty sprzedaży i zwrotu w testach.
- m6, m7, m9: większość scen z kwotami (ceny biletów, zwroty, rozliczenia).
- m8/s01 i m8/s03: nowy cennik liczy na `Money`, stary na `double`; m8/s03 porównuje oba w trybie cienia.
