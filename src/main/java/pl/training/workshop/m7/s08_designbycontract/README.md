# Moduł 7, scena s08. Introduce Design by Contract Checks - pula miejsc

**Technika:** Introduce Design by Contract Checks: warunki wstępne, warunki końcowe, niezmiennik · **Slajd:** 7.8
**Kod:** `start/SeatPool.java` · **Test:** `scripts/warsztat.sh test m7/s08` (albo ⌃R w IntelliJ na `S08ContractTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s08”

## Teoria

Projektowanie przez kontrakt (Bertrand Meyer) traktuje każdą operację jak umowę między klientem a dostawcą. **Warunek wstępny** musi być prawdziwy w chwili wywołania i odpowiada za niego klient. **Warunek końcowy** operacja gwarantuje po zakończeniu. **Niezmiennik klasy** jest prawdziwy przed i po każdej operacji publicznej. Umowa mówi, po czyjej stronie leży błąd: naruszony warunek wstępny to błąd klienta, naruszony warunek końcowy albo niezmiennik to błąd w implementacji.

Java nie ma kontraktów w języku, więc zapisujemy je jako jawne kontrole. Typ wyjątku wskazuje stronę: `IllegalArgumentException` dla warunku wstępnego, `IllegalStateException` dla końcowego i niezmiennika. `assert` się nie nadaje, bo działa tylko z opcją `-ea`, zwykle wyłączoną w produkcji. Kontrola stoi **przed** zmianą stanu, inaczej wyjątek zostawia obiekt zepsuty.

Ważne rozróżnienie: brak miejsc to nie naruszenie kontraktu, tylko przewidziany wynik operacji, którego klient nie zna z góry. Ujemna liczba miejsc to błąd programisty, którego klient mógł uniknąć. Dodanie warunków wstępnych zmienia zachowanie dla błędnych wywołań, więc nie jest refaktoryzacją.

## Sytuacja

`SeatPool` przyjmuje każde wywołanie i po cichu psuje stan:

```java
pool.reserve(-2);   // true, zostaje 102 miejsca w sali na 100
pool.reserve(10);
pool.release(15);   // zostaje 105, więcej niż ma sala
new SeatPool(0);    // sala bez miejsc
```

Nikt nie dostaje błędu, a zepsuty stan wychodzi później, w innym miejscu. Jednocześnie `reserve` zwraca `false`, gdy miejsc jest za mało, i to jest poprawna, udokumentowana odpowiedź, która musi zostać.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s08 0 1` (0 = start).

1. **Warunki wstępne (`step1`, zmiana kontraktu).** Klasa `Contracts` z metodami `require` i `ensure`. `require(capacity > 0)` w konstruktorze, `require(seats > 0)` w `reserve` i `release`, a w `release` także `require(seats <= capacity - remaining)`. Każda kontrola stoi przed pierwszą zmianą pola.
   **Dlaczego:** błędne wywołanie dostaje wyjątek, a obiekt zostaje nietknięty. Poprawne wywołania działają jak dotąd, łącznie z `false` przy braku miejsc. To osobny commit, bo zmienia zachowanie.
2. **Warunki końcowe i niezmiennik (`step2`).** Każda mutacja liczy nową wartość, sprawdza niezmiennik `0 <= remaining <= capacity` dla tej wartości, przypisuje pole i potwierdza `ensure`, że zmieniło się dokładnie o liczbę miejsc.
   **Dlaczego:** dziś te kontrole nigdy nie zawiodą, bo warunki wstępne wykluczają złe dane. Chronią przyszłe zmiany: błąd w arytmetyce wyjdzie od razu, w miejscu powstania.

## Na co uważać

- Wyjątek zamiast `false` przy braku miejsc: to pomylenie przewidzianego wyniku z naruszeniem kontraktu.
- Kontrola po przypisaniu pola: wyjątek zostawia obiekt w stanie łamiącym niezmiennik.
- `assert` zamiast jawnych kontroli: w produkcji nic nie sprawdza.
- Przy dziedziczeniu podklasa może osłabić warunki wstępne i wzmocnić końcowe, nigdy odwrotnie (zasada podstawienia Liskov).

## Testy

- `S08ContractTest.validUsageBehavesTheSame` - poprawne sekwencje operacji dają ten sam wynik i stan w start i obu krokach, łącznie z `false` przy braku miejsc.
- `startSilentlyCorruptsStateForInvalidInput` - dokumentuje problem w start: 102 i 105 wolnych miejsc w sali na 100.
- `preconditionsRejectInvalidInputAndLeaveStateUntouched` - kroki 1 i 2 rzucają `IllegalArgumentException` z komunikatem i nie zmieniają stanu.
- `constructorPreconditionRejectsEmptyHall` - start tworzy salę bez miejsc, kroki odrzucają pojemność 0 i ujemną.

## Efekt

`step2/SeatPool` nie da się wprowadzić w niemożliwy stan. Błędne wywołanie kończy się natychmiast wyjątkiem z czytelnym komunikatem i wskazuje winnego. Dla poprawnych wywołań klasa działa dokładnie jak w start.
