# Moduł 6, scena s17. Limit Instantiation with Singleton i droga od Singletona - cennik

**Technika:** Limit Instantiation with Singleton, potem w kierunku Inline Singleton (Extract Interface, Parameterize Constructor) · **Slajd:** 6.14
**Kod:** `start/TicketDesk.java`, `start/PriceList.java` · **Test:** `scripts/warsztat.sh test m6/s17` (albo ⌃R w IntelliJ na `S17EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s17”

## Teoria

Singleton łączy dwie niezależne decyzje. Pierwsza dotyczy **cyklu życia**: klasa ma tylko jedną instancję. Druga dotyczy **dostępu**: każdy może po nią sięgnąć przez `getInstance()` albo stałą. Pierwsza bywa rozsądna, druga prawie zawsze kosztuje. Zależność od `getInstance()` nie jest widoczna w sygnaturze, test nie może podstawić innego obiektu, a jeśli singleton ma stan zmieniany w czasie działania, testy zaczynają wpływać na siebie nawzajem.

Kerievsky opisuje dwie przeciwne refaktoryzacje. **Limit Instantiation with Singleton** (do wzorca) stosuje się, gdy kod tworzy wiele równoważnych obiektów, a ich tworzenie ma zmierzony koszt. Jest bezpieczna tylko wtedy, gdy obiekt jest niezmienny. **Inline Singleton** (od wzorca) usuwa globalny dostęp: klasy dostają obiekt przez konstruktor, a jedną instancję tworzy korzeń kompozycji, czyli miejsce, w którym składa się aplikację.

Kiedy to przesada: Singleton „bo tak wygodniej”, bez pomiaru kosztu tworzenia, to zmienna globalna w przebraniu. W Javie jednoelementowy `enum` jest najprostszą poprawną implementacją, ale nawet on nie rozwiązuje problemu ukrytej zależności. Dlatego ta scena po wprowadzeniu Singletona od razu robi krok w drugą stronę.

## Sytuacja

`TicketDesk.quote` przy każdym wywołaniu robi `new PriceList()`, a konstruktor `PriceList` parsuje tekst taryfy `"2D=25.00;3D=32.00;IMAX=40.00"`. Cennik po zbudowaniu się nie zmienia, więc wszystkie instancje są równoważne.

```java
Money price = new PriceList().basePrice(format);
```

`PriceList` ma licznik `created()`. To przyrząd pomiarowy: test pokazuje, że trzy wyceny tworzą trzy cenniki. Drugi problem jest mniej widoczny: `TicketDesk` sam tworzy swój cennik, więc nie da się go przetestować z cennikiem promocyjnym.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s17 0 1` (0 = start).

1. **Limit Instantiation with Singleton, forma klasyczna (`step1`).** Konstruktor `PriceList` staje się prywatny, dochodzi pole `static final INSTANCE` i `getInstance()`. Licznik pomiarowy znika. `TicketDesk` woła `PriceList.getInstance()`.
   **Dlaczego:** pomiar pokazał wiele równoważnych instancji, a obiekt jest niezmienny, więc jedna wspólna instancja nie zmienia żadnej wyceny. Instancja powstaje przy inicjalizacji klasy, co JVM robi raz i bezpiecznie wątkowo.
2. **Singleton jako `enum` (`step2`).** `PriceList` staje się enumem z jedną stałą `INSTANCE`. Mapa cen jest niemodyfikowalna (`Map.copyOf`). `TicketDesk` woła `PriceList.INSTANCE`.
   **Dlaczego:** enum daje jednokrotną, bezpieczną wątkowo inicjalizację i odporność na serializację i refleksję, bez ręcznego kodu. To jednak jedna instancja na moduł ładujący klasy, a nie na cały proces. Globalny dostęp i ukryta zależność zostają.
3. **Zależność jawna: Extract Interface i konstruktor z parametrem (`step3`).** Powstaje interfejs `Tariff` z metodą `basePrice`. `PriceList` go implementuje. `TicketDesk` dostaje pole `Tariff` i konstruktor `TicketDesk(Tariff)`, a stary konstruktor bezargumentowy przekazuje do niego `PriceList.INSTANCE`.
   **Dlaczego:** to pierwsze dwa kroki Inline Singleton ze slajdu 6.14. Klient zależy od kontraktu, test podaje cennik jako lambdę i nie potrzebuje globalnego stanu. Dotychczasowi klienci (konstruktor bez argumentów) działają bez zmian.

## Na co uważać

- Scena kończy się **w kierunku** Inline Singleton, nie na jego końcu. Pełne usunięcie wymaga korzenia kompozycji, który tworzy cennik raz i przekazuje go wszystkim kasom. Dopiero wtedy można usunąć `PriceList.INSTANCE` i konstruktor bezargumentowy (kroki 3-4 ze slajdu). Tu zostają, bo korzystają z nich dotychczasowi klienci i testy.
- Gdyby ktoś dodał do singletona `setPromo(...)`, wspólny zmienny stan połączyłby wszystkie testy i wszystkie kasy. To najgorszy wariant.
- W konstruktorze enuma wolno czytać tylko statyczne stałe czasu kompilacji (jak `TARIFF`). Inne pole statyczne w tym miejscu to błąd kompilacji.
- Leniwy singleton z podwójnym sprawdzaniem bez `volatile` jest błędny. Wczesna inicjalizacja albo `enum` tego problemu nie mają.
- Pytanie z sali: cennik ma się zmieniać o północy bez restartu. Wtedy niezmienny singleton nie wystarczy - kasa powinna dostać obiekt, który przy każdym wywołaniu odczytuje bieżący cennik.

## Testy

- `S17EquivalenceTest` - wszystkie warianty (`start`, `step1`, `step2`, `step3`) wyceniają tak samo: 2D w kasie, 3D i IMAX online (+2.00) oraz nieznany format z tym samym komunikatem wyjątku.
- `S17SolutionTest`:
  - `startCreatesAPriceListForEveryQuote` - pomiar w `start`: trzy wyceny to trzy nowe cenniki. Test szuka licznika refleksją. Po `scripts/warsztat.sh jump m6/s17 N` w `start` nie ma już licznika, więc test jest pomijany (JUnit pokazuje go jako „aborted”) - to zamierzone.
  - `singletonReturnsTheSameInstance` - `getInstance()` z kroku 1 zwraca zawsze ten sam obiekt.
  - `injectedTariffNeedsNoGlobalState` - kasa z kroku 3 działa z cennikiem promocyjnym podanym jako lambda, a kasa domyślna dalej liczy według cennika standardowego.

## Efekt

Cennik powstaje raz, a `TicketDesk` zależy od kontraktu `Tariff`, nie od singletona. Globalna instancja jest używana już tylko w jednym miejscu, w konstruktorze bezargumentowym, który pełni rolę tymczasowego korzenia kompozycji. Następny ruch, poza sceną, to przeniesienie tworzenia cennika do miejsca składania aplikacji i usunięcie `INSTANCE`.
