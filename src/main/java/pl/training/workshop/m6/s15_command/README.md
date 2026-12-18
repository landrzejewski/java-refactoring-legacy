# Moduł 6, scena s15. Replace Conditional Dispatcher with Command - konsola kasjera

**Technika:** Replace Conditional Dispatcher with Command (Kerievsky), Extract Method, Extract Class, Move Method · **Slajd:** 6.11
**Kod:** `start/CashierConsole.java` · **Test:** `scripts/warsztat.sh test m6/s15` (albo ⌃R w IntelliJ na `S15EquivalenceTest` i `S15SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s15”

## Teoria

Dyspozytor warunkowy (conditional dispatcher) to instrukcja warunkowa, która po nazwie żądania wybiera kod do wykonania. Kłopot zaczyna się, gdy gałęzie zawierają całą obsługę żądań: metoda rośnie z każdą komendą, łączy niezwiązane operacje, a jednej obsługi nie da się sprawdzić osobno.

Polecenie (Command) zamienia żądanie w obiekt. **Interfejs polecenia** (`ConsoleCommand`) ma jedną metodę wykonania. **Polecenie konkretne** (`SellCommand`, `RefundCommand`, `ReportCommand`) obsługuje jeden rodzaj żądania i pracuje na **odbiorcy** (`Till`, stan kasy). **Wywołujący** (`CashierConsole.handle`) uruchamia polecenie, nie wiedząc, co ono robi. **Klient** tworzy polecenia i rejestruje je u wywołującego (tu konstruktor domyślny konsoli).

Mechanika Kerievsky'ego: wydziel kod każdej gałęzi do metody, przenieś metody do klas poleceń o wspólnym interfejsie, zarejestruj polecenia w mapie pod nazwami, a warunek zastąp wyszukaniem w mapie. Mapa jest wierną zamianą tylko wtedy, gdy każdy warunek porównywał nazwę z jedną stałą, a nazwy są rozłączne. Przy nakładających się warunkach (np. `startsWith`) o wyniku decyduje kolejność i lepszy jest Łańcuch zobowiązań (Chain of Responsibility).

Kiedy to przesada: dla kilku stabilnych komend, z których każda to jedna linia, zwykły `switch` jest czytelniejszy niż klasy poleceń. Sam wzorzec nie daje też kolejkowania, ponawiania ani cofania: każda z tych funkcji to osobna praca.

## Sytuacja

`CashierConsole.handle(line)` rozbiera polecenie, normalizuje nazwę (`toUpperCase(Locale.ROOT)`, więc `sell` i `SELL` działają tak samo) i wybiera gałąź łańcuchem `if`. W każdej gałęzi jest cała obsługa: walidacja argumentów, cennik i zmiana stanu kasy.

```java
if (command.equals("SELL")) {
    String[] sell = args.split(" ", 2);
    ...
} else if (command.equals("REFUND")) {
    ...
} else if (command.equals("REPORT")) {
```

Nowa komenda to kolejny `else if` w tej samej metodzie, a zestawu komend nie da się zmienić bez edycji `handle`.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s15 0 1` (0 = start).

1. **Extract Method dla gałęzi (`step1`).** Ciała gałęzi trafiają do `sell(args)`, `refund(args)` i `report(args)`, wszystkie o sygnaturze `String -> String`. `report` dostaje `args`, choć ich nie używa.
   **Dlaczego:** wspólna sygnatura to przyszły interfejs polecenia. Zachowanie bez zmian.
2. **Polecenia jako obiekty, stan w `Till` (`step2`).** Stan kasy i cennik przechodzą do `Till` (Extract Class). Powstaje interfejs `ConsoleCommand.execute(args, till)` i trzy klasy poleceń z ciałami metod z kroku 1 (Move Method). Konsola trzyma kasę i trzy polecenia, ale nadal wybiera je łańcuchem `if`.
   **Dlaczego:** jedna zmiana naraz. Polecenia nie mają pól: dane żądania i odbiorca przychodzą jako argumenty, więc jeden obiekt polecenia obsłuży dowolnie wiele żądań.
3. **Rejestr zamiast warunku (`step3`).** Konsola trzyma `Map<String, ConsoleCommand>`. Konstruktor domyślny rejestruje „SELL”, „REFUND” i „REPORT”, drugi przyjmuje mapę z zewnątrz. `handle` szuka polecenia po znormalizowanej nazwie, a brak polecenia daje ten sam komunikat co w start.
   **Dlaczego:** dodanie komendy to nowa klasa (albo lambda) i wpis w mapie, bez zmiany `handle`. Mapa jest równoważna warunkom, bo nazwy są rozłączne, a normalizacja została zachowana.

## Na co uważać

- Zgubiona normalizacja nazwy: `sell 1 Diuna` nagle daje „Nieznana komenda”. Pilnuje tego test sesji.
- Normalizowana jest nazwa z wejścia, a nie klucze mapy: polecenie zarejestrowane jako `hello` nigdy się nie wykona.
- Polecenie z polem przechowującym dane poprzedniego żądania to błąd, który wyjdzie przy pierwszym współdzieleniu obiektu, np. między wątkami.
- Znane słabości start zostają, bo refaktoryzacja ich nie naprawia: `SELL` z liczbą większą niż `Integer.MAX_VALUE` kończy się `NumberFormatException`, a `REFUND` przyjmuje zwrot filmu, którego w sesji nie sprzedano. Ich naprawa to zmiana zachowania na osobny krok z własnym testem.
- Cofanie (`UNDO`) wymaga, żeby polecenie pamiętało, co zmieniło. To rozszerzenie zachowania, a nie część tej refaktoryzacji.

## Testy

- `S15EquivalenceTest` - sesja poleceń w start i każdym kroku: sprzedaż, sprzedaż małymi literami, zwrot i raport, a także błędne polecenia (zły format, nieznany film, zwrot bez biletów, nieznana komenda, nazwa ze spacjami wokół), które nie zmieniają stanu kasy.
- `S15SolutionTest` - `newCommandIsJustARegistryEntry` dowodzi, że nowe polecenie (lambda „HELLO”) działa po samym wpisie w mapie, z zachowaną normalizacją nazwy, a polecenie spoza mapy daje „Nieznana komenda”.

## Efekt

`handle` nie wie nic o komendach: rozbiera polecenie, szuka go w mapie i wykonuje. Każda komenda ma własną klasę, którą da się sprawdzić osobno, a stan kasy jest w jednym miejscu, w `Till`.
