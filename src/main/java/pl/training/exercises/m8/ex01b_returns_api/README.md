# m8/ex01b – Dział zwrotów przejmowany trasa po trasie

**Do sceny:** m8/s01b · **Slajdy:** 8.1 (Figowiec dusiciel · Przebieg i ograniczenia figowca dusiciela)
**Technika:** figowiec dusiciel / Strangler Fig, punkt przechwycenia z tabelą tras
**Kod:** `start/ReturnsDesk.java`, `start/ReturnsApplication.java` · kontrakt (nie zmieniaj): `ReturnsApi`, `ReturnsRequest`, `ReturnsDatabase`, `ReturnRow`, `ReturnRoute`, `RoutedReturnsApi`, `ReturnsApplication.api(ReturnsDatabase, Clock)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m8.ex01b_returns_api.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`ReturnsDesk` obsługuje trzy operacje działu zwrotów: `registerReturn`, `returnStatus` i `refundReturn`. Aplikacja obsługi klienta parsuje jego odpowiedzi, np. `OK RET-1 18.12.2026` albo `RET-1;REGISTERED;49.90;18.12.2026`.

Nowy zespół ma przejąć rejestrowanie i status zwrotów. Zwrot pieniędzy zostaje na razie w starym kodzie, bo czeka na integrację z bramką. Klienci wołają `ReturnsDesk` bezpośrednio, więc nie da się przekierować jednej operacji.

## Zadanie

Zbuduj punkt przechwycenia z tabelą tras (`RoutedReturnsApi`, `ReturnRoute`). Skieruj `registerReturn` i `returnStatus` do nowej obsługi `returns-v2`, a `refundReturn` zostaw w `legacy`.

Nie zmieniaj:

- kontraktu;
- formatu odpowiedzi;
- okna zwrotu.

## Kroki

1. **Punkt przechwycenia, który wszystko kieruje do `legacy`.** `ReturnsApplication.api` zwraca router. Każda trasa ma właściciela i warunek usunięcia. Testy start muszą przejść bez zmian.
   **Dlaczego:** klienci przechodzą na punkt przechwycenia, zanim cokolwiek zmieni właściciela.
2. **Nowa obsługa `registerReturn` i trasa do niej.** Zapisz wprost format daty `dd.MM.yyyy` i okno 30 dni włącznie (`> 30` odrzuca).
   **Dlaczego:** wycinek pionowy, czyli cała operacja. Wynik musi być w dotychczasowym formacie.
3. **`returnStatus` tą samą drogą.**
   **Dlaczego:** każdy krok osobno, każdy z możliwością wycofania jedną trasą.

## Na co uważać

- **Data ISO zamiast `dd.MM.yyyy`.** „Nowoczesny format” psuje aplikację klienta. Łapią to `registerRespondsWithPolishDate` i `statusFormat`.
- **Okno zwrotu.** `>= 30` zamiast `> 30` (albo `isBefore` tam, gdzie potrzeba `!isAfter`) przesuwa granicę o dzień. Łapie to `returnWindowBoundary` (18.11 przyjęty, 17.11 odrzucony).
- **Reguły w routerze.** „Router sprawdzi okno zwrotu, zanim wybierze obsługę” to już trzeci system. `SolutionTest.routerHoldsNoBusinessRules` sprawdza, czy router nie czyta parametrów, dat ani kwot.
- **Wspólne dane.** Zwrot zarejestrowany w nowej obsłudze stary kod musi umieć rozliczyć. Format `ReturnRow` i statusy to wspólny kontrakt (`refundOnSharedData`).

## Gotowe, gdy

- `StartTest` jest zielony na twoim kodzie, a `SolutionTest` na rozwiązaniu.
- Router nie zawiera ani jednej reguły biznesowej.
- Każda trasa ma niepustego właściciela i warunek usunięcia.
- Wycofanie operacji to jedno wywołanie `routeTo(operacja, "legacy")`.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. `ReturnsDesk` jest skopiowany bez zmian, bo nadal obsługuje `refundReturn`, a przy wycofaniu także pozostałe operacje. Usunięcie jego gałęzi `registerReturn` i `returnStatus` to osobny commit po spełnieniu `removeWhen` tras.
