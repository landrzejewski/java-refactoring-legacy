# Moduł 2, scena s02. Pokrycie kodu - pełne linie, pominięta gałąź i słabe asercje

**Technika:** pokrycie linii i gałęzi, testy mutacyjne, przypadki testowe z granic reguły · **Slajd:** 2.6
**Kod:** `start/RefundSuite.java` (zestaw testów), `TracedRefundPolicy.java` (kod produkcyjny) · **Test:** `scripts/warsztat.sh test m2/s02` (albo ⌃R w IntelliJ na `S02CoverageTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/02-testy-jako-siatka-bezpieczenstwa.md`, sekcja „Scena s02”

## Teoria

Pokrycie kodu (code coverage) mierzy, która część kodu wykonała się podczas testów. Narzędzie, np. JaCoCo, dopisuje do programu liczniki. Pokrycie linii liczy wykonane linie, a pokrycie gałęzi osobno prawdziwą i fałszywą stronę każdego warunku. Pokrycie gałęzi jest dokładniejsze: `if` bez `else` ma pokryte wszystkie linie już wtedy, gdy warunek był zawsze prawdziwy.

Pokrycie mówi, co zostało **wykonane**, a nie co zostało **sprawdzone**. Linia bez asercji jest pokryta tak samo jak linia z asercją. O sile testów więcej mówi test mutacyjny: narzędzie (np. PIT) wprowadza do kodu mały błąd, nazywany mutantem, np. zamienia `<` na `<=`, i uruchamia testy. Jeśli któryś test nie przejdzie, mutant jest „zabity”. Jeśli wszystkie przejdą, w tym miejscu testy nie wykryłyby podobnego błędu.

Pokrycie dobrze wskazuje kod, którego nikt nie wykonał, więc przed refaktoryzacją warto przejrzeć niewykonane gałęzie. Jako cel zespołu (próg 80%) zachęca jednak do testów bez asercji (prawo Goodharta). Przypadki testowe lepiej wyprowadzać z reguł biznesowych i ich granic niż z raportu.

## Sytuacja

`TracedRefundPolicy` liczy zwrot za anulowane bilety według reguły CineLegacy: 24 godziny i więcej przed seansem cała kwota, mniej połowa, po rozpoczęciu nic; potrącenie 3.00, zwrot nie może być ujemny. Kod ma pięć liczonych linii i dwa warunki (cztery gałęzie), a liczniki `Coverage` naśladują JaCoCo.

`start/RefundSuite` ktoś napisał po to, żeby raport był zielony:

```java
policy.refund(0, Money.of("100.00"));
```

Dla 0 godzin oba warunki są prawdziwe, więc wykonuje się każda linia: raport pokazuje 5/5 linii. Wynik jest wyrzucany, więc zestaw przepuszcza każdą z pięciu wersji z `Mutants`: przesuniętą granicę 24 godzin, zwrot w chwili rozpoczęcia seansu, 40% zamiast 50%, brak potrącenia i ujemny zwrot. Pełne pokrycie linii i zero wykrytych błędów.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m2/s02 0 1` (0 = start). Odczyty po każdym kroku:

| Zestaw | Linie | Gałęzie | Wykryte mutanty |
| --- | --- | --- | --- |
| start: wywołanie bez asercji | 5/5 | 2/4 | 0/5 |
| krok 1: asercja | 5/5 | 2/4 | 1/5 |
| krok 2: druga strona warunków | 5/5 | 4/4 | 2/5 |
| krok 3: granice i mała kwota | 5/5 | 4/4 | 5/5 |

1. **Asercja zamiast samego wywołania (`step1`).** Wynik tego samego wywołania trafia do asercji: po rozpoczęciu seansu zwrot wynosi 0.00.
   **Dlaczego:** dane wejściowe się nie zmieniają, więc raport pokrycia jest identyczny. Raport nie odróżnia testu z asercją od testu bez niej. Mutant „zwrot także w chwili rozpoczęcia” odróżnia.
2. **Druga strona każdego warunku (`step2`).** Dochodzi przypadek „dwa dni wcześniej” (48 godzin), w którym oba warunki są fałszywe. Pokrycie gałęzi rośnie do 4/4.
   **Dlaczego:** do tego raport pokrycia nadaje się najlepiej: pokazał niewykonane gałęzie. Mimo kompletu linii i gałęzi trzy mutanty nadal przechodzą. 48 godzin leży daleko od granicy 24, a linia z połową kwoty wykonała się tylko dla 0 godzin, gdzie jej wynik nadpisało zero.
3. **Przypadki z reguł, nie z raportu (`step3`).** Każda granica dostaje przypadek z obu stron: 0 i 1 godzina oraz 23 i 24 godziny. Mała kwota 4.00 (połowa to 2.00, mniej niż potrącenie) sprawdza, że zwrot nie spada poniżej zera.
   **Dlaczego:** granica to miejsce, w którym najłatwiej o pomyłkę `<` kontra `<=`. Dolnego limitu kwoty raport w ogóle nie pokazuje, bo `max(Money.ZERO)` nie ma gałęzi. Pokrycie nie zmieniło się od kroku 2, a wykryte mutanty rosną z 2 do 5.

## Na co uważać

- Próg pokrycia jako cel zespołu zachęca do testów bez asercji, takich jak ten w `start`.
- Jedna średnia dla całego systemu ukrywa moduł bez testów wśród dobrze pokrytych getterów.
- Linia może się wykonać, a jej wynik zniknąć przed asercją. Tutaj połowa kwoty liczona dla 0 godzin zostaje nadpisana zerem.
- Nie każdego mutanta da się zabić: mutant równoważny (zmiana, która nie zmienia zachowania) przejdzie każdy test.
- Liczniki w tej scenie są napisane ręcznie, żeby było widać, co się liczy. W projekcie pokrycie mierzy JaCoCo (`mvn verify`, raport w `target/site/jacoco`), a mutanty generuje PIT.

## Testy

- `S02CoverageTest.everySuiteAcceptsTheCorrectCode` - każdy z czterech zestawów przechodzi na poprawnym kodzie. Nazwa każdego przypadku to odczyt zestawu (linie, gałęzie, mutanty), więc tabelę powyżej widać na liście testów.
- `startCoversEveryLineAndCatchesNothing` - teza sceny dla `start`: 5/5 linii, 2/4 gałęzi, 0/5 mutantów. Jest pomijany, gdy w `start` pojawi się asercja (po `next`, `jump` albo przy pracy na żywo).
- `step1...`, `step2...`, `step3KillsEveryMutant` - odczyty kolejnych kroków; ostatni dowodzi, że zestaw z granic reguły wykrywa 5 z 5 mutantów przy tym samym pokryciu co krok 2.

## Efekt

Pięć przypadków opisuje całą regułę: trzy przedziały czasu, dwie granice i dolny limit kwoty. Raport pokrycia pokazał, czego nikt nie wykonał. Przypadki, które naprawdę chronią regułę, wynikły z jej treści.
