# Warsztat CineLegacy

CineLegacy to wymyślony, stary system kina: seanse, miejsca, bilety, zniżki, rezerwacje, płatności, powiadomienia, raporty i rozliczenia z dystrybutorem. Na jego kodzie pokazujemy krok po kroku techniki z modułów 2-9 szkolenia. Każdy temat ze slajdów ma krótką **scenę**: kod wyjściowy z problemem, gotowe stany po każdym ruchu i testy, które pilnują zachowania.

Warsztat różni się od ćwiczeń (`src/main/java/pl/training/exercises`). Ćwiczenie to zadanie do samodzielnej pracy w osobnej domenie. Scena to krótki pokaz na wspólnym kodzie kina, prowadzony na żywo przez prowadzącego, który uczestnik może potem powtórzyć sam. Te same sceny istnieją w C# (`csharp/src/Training.Workshop`) i TypeScript (`typescript/src/workshop`).

## Co jest w tym katalogu

```
workshop/
  legacy/          stary system: CinemaManager (God Class) i jego statyczne zależności; materiał wszystkich modułów
  shared/          Money - wspólny typ kwoty, którego nie refaktoryzujemy
  m2/ ... m9/      moduły szkolenia, każdy z kilkoma scenami
```

Zacznij od [legacy](legacy/README.md): tam jest kod, z którego wycięto sceny, i lista jego zapachów z odwołaniami do scen, które je naprawiają.

## Jak zbudowana jest scena

```
workshop/m6/s08_state/
  README.md        teoria, sytuacja, kroki z uzasadnieniem, pułapki, testy
  Booking*.java    pliki wspólne sceny: stabilny kontrakt, z którego korzystają testy (opcjonalnie)
  start/           kod wyjściowy z zapachem albo pułapką - na nim pracujesz
  step1/ step2/    kompletny stan kodu po kroku 1, 2, ...; ostatni krok to rozwiązanie wzorcowe
src/test/java/pl/training/workshop/m6/s08_state/
  S08EquivalenceTest   te same przypadki na start i na każdym kroku: zachowanie się nie zmienia
  S08SolutionTest      dowód tezy sceny; testy start... celowo opisują problem w start
```

Para `SNNEquivalenceTest` i `SNNSolutionTest` to najczęstszy układ. Część scen ma testy nazwane od swojej tezy, np. `S13GoldenMasterTest` w m7 albo `S14ContractTest`. README sceny wymienia jej testy w sekcji „Testy”.

- Klasy w `start` i `stepN` mają te same nazwy. Różni się tylko pakiet, więc kroki można porównać plik po pliku.
- Testy `start...` w `SNNSolutionTest` opisują problem w kodzie wyjściowym. Gdy naprawisz `start` na żywo, zrobią się czerwone albo zostaną pominięte i to jest oczekiwane.
- Sceny, w których zmiana zachowania jest tematem (np. Design by Contract, zmiana kontraktu), mają osobne oczekiwania dla wariantów. README sceny mówi to wprost.
- Moduł 2 jest wyjątkiem: tam zmienia się kod testów, a nie kod produkcyjny. Zestaw testów jest zwykłą klasą w `start` i `stepN`, a test sceny to „test testów” (`S01SuiteQualityTest`, `S02CoverageTest`).

## Jak pracować ze sceną

Skrypt `scripts/warsztat.sh` (macOS, Linux, Git Bash, WSL) obsługuje sceny we wszystkich trzech językach. W systemie Windows użyj `scripts\warsztat`, np. `scripts\warsztat next`. Wymaga Node.js i Gita.

```bash
scripts/warsztat.sh list m6              # sceny modułu i ich kroki (bez argumentu: wszystkie moduły)
scripts/warsztat.sh test m6/s08          # testy jednej sceny (albo całego modułu: test m6)
scripts/warsztat.sh diff m6/s08 0 1      # co zmienia krok 1 względem start (0 = start z repozytorium)
scripts/warsztat.sh diff m6/s08 1 2 --word  # ten sam diff, zmiany podświetlone w obrębie linii
scripts/warsztat.sh next m6/s08          # wstaw następny krok do start i pokaż, co się zmieniło
scripts/warsztat.sh prev                 # krok wstecz (skrypt pamięta ostatnią scenę)
scripts/warsztat.sh status               # który krok jest teraz w start
scripts/warsztat.sh jump m6/s08 2        # skopiuj step2 do start (przeskok, gdy brakuje czasu)
scripts/warsztat.sh reset m6/s08         # przywróć start z repozytorium
```

Język wybiera opcja `--lang java|cs|ts` przed komendą, np. `scripts/warsztat.sh --lang cs test m6/s08`. Bez niej skrypt używa ostatnio wybranego języka, a na początku Javy.

Pętla pracy z jedną sceną:

1. Przeczytaj `README.md` sceny i otwórz klasy w `start`. Uruchom test sceny: na początku wszystko jest zielone.
2. Wykonaj pierwszy ruch w IDE, najlepiej automatyczną refaktoryzacją. Uruchom test.
3. Porównaj swój wynik z gotowym krokiem: `scripts/warsztat.sh diff m6/s08 0 1`.
4. Jeśli coś się rozjedzie, `next` wstawi gotowy krok do `start`. Po zakończeniu `reset` przywraca kod wyjściowy.

`next`, `prev`, `jump` i `reset` nadpisują katalog `start`, a `reset` odtwarza go z ostatniego commita. Jeśli chcesz zachować własną wersję, skopiuj ją wcześniej w inne miejsce.

Test sceny w IntelliJ: ikona przy klasie testu sceny, a potem ⌃R, żeby uruchamiać go ponownie.

## Spis modułów

| Moduł | Temat | Sceny | Przewodnik prowadzącego |
| --- | --- | --- | --- |
| [m2](m2/README.md) | Testy jako siatka bezpieczeństwa: obiekty zastępcze, pokrycie i testy mutacyjne | 2 (s01-s02) | `02-testy-jako-siatka-bezpieczenstwa.md` |
| [m3](m3/README.md) | Zasady dobrego projektowania: DRY, KISS, YAGNI, SOLID, czysta architektura | 12 (s01-s12) | `03-zasady-dobrego-projektowania.md` |
| [m4](m4/README.md) | Podstawowe refaktoryzacje: Rename, Extract, Inline, Move, Encapsulate | 12 (s01-s12) | `04-podstawowe-refaktoryzacje.md` |
| [m5](m5/README.md) | Refaktoryzacje hierarchii klas: Pull Up, Push Down, Extract Superclass/Subclass/Interface, kompozycja | 16 (s01-s16) | `05-refaktoryzacje-hierarchii-klas.md` |
| [m6](m6/README.md) | Refaktoryzacje do wzorców projektowych: Strategy, State, Observer, Composite, Command i inne | 20 (s01-s20) | `06-refaktoryzacje-do-wzorcow-projektowych.md` |
| [m7](m7/README.md) | Zaawansowane refaktoryzacje: rozrywanie zależności, długie metody, God Class, kontrakty | 15 (s01-s15) | `07-zaawansowane-refaktoryzacje.md` |
| [m8](m8/README.md) | Strategie i dobre praktyki: Branch by Abstraction, Strangler Fig, Parallel Run, ADR, bramki jakości, Expand and Contract | 11 (s01-s11) | `08-strategie-i-dobre-praktyki.md` |
| [m9](m9/README.md) | Od monolitu spaghetti do modularnego monolitu: moduły, właściciel tabeli, konteksty, agregat, zdarzenia | 6 (s01-s06) | `09-od-monolitu-do-modulow.md` |

Przewodniki prowadzącego leżą w `src/main/resources/md/warsztat/przewodnik/`, a zadania dla uczestników (bez rozwiązań) w `src/main/resources/md/warsztat/zadania/`. Moduł 1 (wprowadzenie do kodu legacy) jest tylko na slajdach. Jego punktem odniesienia w kodzie jest [legacy](legacy/README.md) i golden master `CinemaManagerGoldenMasterTest`.

## Sugerowana kolejność

1. [legacy](legacy/README.md): przeczytaj `CinemaManager` i uruchom golden master. Zobacz, czego tu nie da się bezpiecznie zmienić.
2. [m2](m2/README.md): skąd wiadomo, że testy naprawdę chronią refaktoryzację.
3. [m3](m3/README.md) i [m4](m4/README.md): zasady i podstawowe ruchy w IDE.
4. [m5](m5/README.md) i [m6](m6/README.md): hierarchie i wzorce.
5. [m7](m7/README.md): duże refaktoryzacje, na końcu kampania na kopii `CinemaManager` (m7/s13).
6. [m8](m8/README.md) i [m9](m9/README.md): jak to wdrażać w żywym systemie i jak dzielić monolit na moduły.

Wszystkie testy warsztatu naraz: `mvn -q test -Dtest='pl.training.workshop.**'`.
