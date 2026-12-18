# m4/ex07 – Punkty lojalnościowe w publicznym polu: trzy serwisy, trzy reguły

**Do sceny:** m4/s07 · **Slajdy:** 4.7
**Technika:** hermetyzacja pola / Encapsulate Field, usunięcie metody zapisu / Remove Setting Method, Tell, Don't Ask
**Kod:** `start/LoyaltyAccount.java`, `start/OrderService.java`, `start/ReturnService.java`, `start/RewardService.java` · kontrakt (nie zmieniaj): `PropertyExport`, konstruktor `LoyaltyAccount(String, int)` i sygnatury metod trzech serwisów
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex07_loyalty_points.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`LoyaltyAccount.points` to publiczne pole `int`. Zmieniają je trzy serwisy:

- `OrderService` dopisuje punkty za zakup;
- `ReturnService` odbiera punkty za zwrócony towar i pozwala zejść poniżej zera;
- `RewardService` wymienia punkty na nagrodę, ale najpierw sprawdza saldo.

Konto trafia do CRM przez `PropertyExport`, który działa jak Jackson: czyta pola publiczne i metody `getX()`.

Marketing chce wprowadzić wygasanie punktów po roku. Dziś trzeba by dopisać tę logikę w trzech serwisach.

## Zadanie

Ukryj pole `points` i zastąp zapisy z zewnątrz operacjami konta. Każda operacja ma zachować dokładnie tę regułę, którą miał jej serwis. Format eksportu ma się nie zmienić.

## Kroki

1. **Metody dostępu.** `getPoints()`/`setPoints()` (i `getCustomerId()`), serwisy przechodzą na nie po jednym.
   **Dlaczego:** każde miejsce to mała zmiana, pole publiczne jeszcze działa. Przedrostek `get` jest potrzebny, żeby eksport widział klucz.
2. **Pola prywatne.**
   **Dlaczego:** kompilator wskaże pominięte odwołania.
3. **Operacje.** `earn`, `spend` (ze sprawdzeniem salda przeniesionym z `RewardService`) i `revoke` (bez sprawdzenia, jak w `ReturnService`). Serwisy wołają operacje, a `setPoints` znika.
   **Dlaczego:** konto kontroluje każdą zmianę punktów. Wygasanie to potem zmiana w jednej klasie.

## Na co uważać

- **Jedna operacja „odejmij” dla wymiany i zwrotu.** `ReturnService` przełączony na `spend` rzuca „za mało punktów” przy zwrocie po wymianie. Łapie to `returnAfterRewardGoesNegative` (sprawdzone na kopii rozwiązania). Zwrot i wymiana to dwie różne reguły dziedziny, więc dostają dwie operacje.
- **Walidacja „przy okazji”.** Zakaz salda ujemnego w `revoke` to nowa reguła, czyli zmiana zachowania: osobny commit i osobny test. Ten sam test charakteryzujący ją wykryje.
- **Format eksportu.** `points()` zamiast `getPoints()` usuwa klucz `points` z JSON, a nowy publiczny getter (np. `getTier()`) dodaje klucz. Łapie to `exportFormatIsUnchanged`.

## Gotowe, gdy

- `StartTest` jest zielony.
- `LoyaltyAccount` nie ma publicznych pól ani `setPoints`.
- Żaden serwis nie liczy nowego salda samodzielnie.

## Rozwiązanie

`solution/`. Javadoc `LoyaltyAccount` mówi, która operacja przejęła regułę którego serwisu. Komunikat wyjątku w `spend` jest ten sam co w dawnym `RewardService`, bo też należy do zachowania.
