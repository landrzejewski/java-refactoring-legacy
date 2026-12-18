# Moduł 5, scena s13. Hierarchie sealed i wyczerpujący switch

**Technika:** zamknięcie hierarchii (`sealed`), wyczerpujący `switch` z dopasowaniem typu · **Slajd:** 5. Hierarchie zamknięte (sealed)
**Kod:** `start/Ticket.java`, `start/PriceCalculator.java` · **Test:** `scripts/warsztat.sh test m5/s13` (albo ⌃R w IntelliJ na `S13SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s13”

## Teoria

Klasa i interfejs są domyślnie otwarte: implementację może dodać każdy, także w innym module, więc kompilator nie zna pełnej listy podtypów. Kod, który rozróżnia warianty łańcuchem `instanceof`, musi mieć gałąź "na resztę", a nowy wariant wpada do niej po cichu.

Od Javy 17 typ można zadeklarować jako `sealed` i wymienić dozwolone podtypy w `permits`. Każdy z nich jest `final`, `sealed` albo `non-sealed` (rekordy są `final` z natury). Wyrażenie `switch` po typie zamkniętej hierarchii (Java 21) musi obsłużyć wszystkie podtypy, a kompilator to sprawdza. Dodanie wariantu wywraca kompilację w każdym takim `switch`, zamiast dawać cichy błąd w działaniu.

Ochrona działa tylko przy rekompilacji. Stary, skompilowany wcześniej `switch` uruchomiony z nowym wariantem rzuca `MatchException`. Gałąź `default` wyłącza sprawdzanie kompletności. Zamknięcie hierarchii psuje też tych, którzy implementowali typ spoza listy `permits`.

## Sytuacja

Otwarty interfejs `Ticket` z rekordami `StandardTicket`, `StudentTicket`, `SeniorTicket` i kalkulator:

```java
if (ticket instanceof StudentTicket) {
    return 25;
} else if (ticket instanceof SeniorTicket) {
    return 30;
}
return 0;
```

Bilet normalny nie jest wymieniony wprost, tylko "wpada" w `return 0`. Tak samo wpadnie każdy nowy typ, np. bilet dziecięcy z 40% zniżki, bez żadnego ostrzeżenia.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s13 0 1` (0 = start).

1. **`sealed` i `permits` (`step1`).** `Ticket` staje się `sealed interface ... permits StandardTicket, StudentTicket, SeniorTicket` (w IntelliJ: Seal class, ⌥⏎). Rekordów nie trzeba zmieniać.
   **Dlaczego:** lista wariantów jest zamknięta i zapisana w jednym miejscu, a obcy typ już nie przejdzie. Kalkulator się jeszcze nie zmienia, bo łańcuch `if` nie jest sprawdzany pod kątem kompletności.
2. **Wyczerpujący `switch` (`step2`).** `discountPercent` to wyrażenie `switch (ticket)` z gałęzią dla każdego wariantu, także `case StandardTicket _ -> 0`, i bez `default`.
   **Dlaczego:** bez `default` kompilator sprawdza, czy obsłużono wszystkie typy z `permits`. Ceny się nie zmieniają.
3. **Nowy typ biletu wymusza obsługę (`step3`).** Powstaje rekord `ChildTicket` i trafia do `permits`. `PriceCalculator` przestaje się kompilować ("the switch expression does not cover all possible input values"), więc dopisujemy `case ChildTicket _ -> 40`.
   **Dlaczego:** to cała wartość `sealed`: nowy wariant zamienia cichy błąd w błąd kompilacji, który wskazuje miejsce do poprawy.

## Na co uważać

- Zachowanie świadomie się zmienia: obce implementacje `Ticket` nie są już możliwe.
- `default` w `switch` po typie `sealed` wyłącza sprawdzanie kompletności. Wracamy wtedy do cichego błędu.
- `permits` obejmuje tylko bezpośrednie podtypy. Pośrednia nadklasa (np. po Extract Superclass) zmienia oba poziomy.
- Nowy wariant jest zgodny binarnie, ale stare skompilowane `switch` rzucą `MatchException`. Dotyczy to wtyczek i modułów budowanych osobno.

## Testy

- `S13EquivalenceTest` - ceny znanych biletów (normalny, studencki, senior) są identyczne w start i każdym kroku.
- `S13SolutionTest` - `startSilentlyGivesUnknownTicketNoDiscount` tworzy w czasie działania obcy bilet (przez `Proxy`) i pokazuje 0% zniżki; zrobi się czerwony, gdy zamkniesz hierarchię w start. Pozostałe sprawdzają listę `permits`, cenę biletu dziecięcego (25.00 -> 15.00) i `MatchException`: test kompiluje `PriceCalculator` ze `step2` i uruchamia go z hierarchią ze `step3`.

## Efekt

`sealed` i wyczerpujący `switch` bez `default`. Wariant dodany w źródle jest obsłużony, bo inaczej build się nie uda.
