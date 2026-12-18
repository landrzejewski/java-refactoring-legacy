# Moduł 6, scena s08. Replace State-Altering Conditionals with State - status rezerwacji

**Technika:** Replace State-Altering Conditionals with State (Kerievsky), Extract Method · **Slajd:** 6.7
**Kod:** `start/Reservation.java` · **Test:** `scripts/warsztat.sh test m6/s08` (albo ⌃R w IntelliJ na `S08EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s08”

## Teoria

Stan (State) pasuje do obiektu, który przechodzi przez kolejne etapy, a jego operacje działają inaczej w każdym etapie. Rezerwacja jest nowa, opłacona, wykorzystana, wygasła albo anulowana. Od tego zależy, czy wolno ją opłacić, wykorzystać, unieważnić i jakie skutki to ma (zwrot, zwolnienie miejsc).

Role: **Kontekst** (`Reservation`) trzyma dane i referencję do bieżącego stanu, a każdą operację przekazuje stanowi. **Stany konkretne** (`NewState`, `PaidState`, `ClosedState`) implementują operacje tak, jak mają działać w danym etapie, i same wskazują następny stan. Przejście to podmiana referencji. Operacja niedozwolona w danym stanie domyślnie rzuca wyjątek, bo pusta metoda po cichu zmieniłaby zachowanie.

Stan wygląda jak Strategia (obiekt, któremu delegujemy), ale różni się tym, kto wybiera wariant i jak często. Strategię wybiera klient, zwykle raz. Stan zmienia się wielokrotnie, w wyniku operacji samego obiektu, a stany znają swoich następców. Przy dwóch stanach i jednej operacji zwykły `switch` jest czytelniejszy niż osobne klasy.

Zanim zaczniemy przenosić kod, spisujemy tabelę przejść: stan x operacja -> nowy stan, efekty, wyjątek. To ona jest kontraktem refaktoryzacji.

## Sytuacja

`Reservation` ma pole `Status status`, a każda z operacji `pay`, `use`, `expire`, `cancel` zaczyna się od warunków na tym polu i sama go zmienia:

```java
public void cancel() {
    if (status == Status.NEW) {
        status = Status.CANCELLED;
        effects.add("seats released");
    } else if (status == Status.PAID) {
        status = Status.CANCELLED;
        effects.add("refund");
        effects.add("seats released");
    } else {
        throw new IllegalStateException("cannot cancel in " + status);
    }
}
```

Reguły przejść są rozsiane po czterech metodach. Żeby ustalić, co wolno zrobić z opłaconą rezerwacją, trzeba przeczytać całą klasę. Nowy status oznacza zmianę każdej operacji. Do tego `pay` ma ważną kolejność: najpierw obciąża bramkę, potem zmienia status. Gdy bramka rzuci wyjątek, rezerwacja zostaje NEW.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s08 0 1` (0 = start).

0. **Najpierw tabela przejść.** `S08EquivalenceTest` zawiera 5 stanów x 4 operacje (20 wierszy) i przypadek awarii bramki. Przeczytaj ją przed pierwszym ruchem.
1. **Obiekt stanu zamiast pola (`step1`).** Pole `status` zastępuje `ReservationState state`. Stany to stałe enum: `NewState`, `PaidState` i wspólny `ClosedState` dla trzech stanów końcowych. Warunki zostają, tylko porównują `state.status()`. Extract Method: `charge()`, `moveTo(next)`, `record(effect)`.
   **Dlaczego:** to przygotowanie miejsca, do którego przeniesiemy gałęzie warunków. Zachowanie na pewno się nie zmienia, bo logika jest ta sama. Trzy stany końcowe zachowują się identycznie (każde przejście to błąd), więc wystarczy jeden typ.
2. **`pay` i `use` do stanów (`step2`).** Interfejs stanu dostaje metody domyślne `pay(reservation)` i `use(reservation)`, które rzucają `cannot X in STATUS`. `NewState` nadpisuje `pay`, `PaidState` nadpisuje `use`. W `Reservation` te operacje tylko delegują: `state.pay(this)`.
   **Dlaczego:** gałąź warunku trafia do klasy stanu, którego dotyczy. Kolejność „bramka - zmiana stanu - efekt” zostaje dokładnie jak w start, co pilnuje test awarii bramki.
3. **`expire` i `cancel` do stanów (`step3`).** Domyślne metody `expire` i `cancel`. `NewState` nadpisuje `expire` i `cancel`, `PaidState` nadpisuje `cancel` (zwrot i zwolnienie miejsc). Łańcuch `if/else if` z `cancel` rozkłada się na dwa stany, a kontekst już tylko deleguje.
   **Dlaczego:** tabelę przejść da się teraz przeczytać z kodu stanów. Nowy stan to nowa klasa z nadpisaniem tylko dozwolonych operacji.

## Na co uważać

- Zamiana kolejności „zmiana stanu” i „obciążenie bramki” przy okazji przenoszenia kodu to inna semantyka przy awarii: rezerwacja zostałaby opłacona bez płatności.
- Domyślna metoda stanu musi rzucać wyjątek z tym samym komunikatem co start, a nie być pusta.
- `Status` zostaje jako trwały format (baza, API). Obiekty stanów to szczegół wewnętrzny `Reservation`.
- Wzorzec nie daje atomowości przejść: współbieżne `pay` i `cancel` nadal wymagają synchronizacji, `volatile` na polu stanu nie wystarczy.
- Kilka niezależnych osi stanu (np. płatność i obecność na sali) w jednej hierarchii prowadzi do eksplozji klas. Wtedy lepsze są osobne obiekty stanu dla każdej osi.

## Testy

- `S08EquivalenceTest` - tabela przejść 5 x 4 plus awaria bramki (21 przypadków x 4 warianty = 84 testy). Każdy wiersz sprawdza status po operacji, listę efektów w kolejności i komunikat wyjątku. Wiersz „bramka niedostępna” pilnuje, że po awarii rezerwacja zostaje NEW bez efektów.
- Scena nie ma osobnego testu rozwiązania: jej tezą jest, że zachowanie się nie zmienia, a dowodem jest ta sama tabela dla start i wszystkich kroków.

## Efekt

`Reservation` tylko deleguje i przechowuje dane. Każdy stan zawiera dokładnie te przejścia, na które pozwala, więc tabelę przejść czyta się z kodu. Nowy status, np. „zawieszona”, to nowa stała stanu z nadpisanymi dozwolonymi operacjami, bez zmian w pozostałych stanach i w operacjach kontekstu.
