# Refaktoryzacja kodu legacy

Materiały szkoleniowe składają się z trzech części:

- prezentacji do samodzielnego czytania;
- warsztatu ShopLegacy, czyli starego sklepu internetowego refaktoryzowanego małymi krokami;
- ćwiczeń dla uczestników.

Wszystkie przykłady są w Javie.

| Co | Gdzie |
| --- | --- |
| prezentacja | `src/main/resources/refaktoryzacja-kodu-legacy-slajdy.md` (Marp), wersja HTML: `src/main/resources/refaktoryzacja-kodu-legacy-slajdy.html` |
| stary system ShopLegacy (punkt wyjścia) | `src/main/java/pl/training/workshop/legacy` |
| sceny warsztatu | `src/main/java/pl/training/workshop/m1` … `m9`, testy: `src/test/java/pl/training/workshop` |
| ćwiczenia | `src/main/java/pl/training/exercises` (spis: `exercises/README.md`), testy: `src/test/java/pl/training/exercises` |
| zadania dla uczestników | `src/main/resources/zadania/` |
| wspólne narzędzia testowe | `src/test/java/pl/training/support` |

## Jak warsztat odpowiada prezentacji

Każdy punkt prezentacji N.M ma jedną scenę warsztatu `mN/sMM` i jedno ćwiczenie `mN/exMM`. Przykładowo punkt 6.7 (wzorzec Stan) to scena `m6/s07_state` i ćwiczenie `m6/ex07_returns_state`.

Numeracja ma dwa wyjątki:

- **Punkt z kilkoma niezależnymi technikami** ma kilka scen z sufiksem literowym, np. 3.2 SOLID to `m3/s02a_srp` … `m3/s02e_dip`.
- **Slajdy bez numeru z treścią merytoryczną** dostają `s00` (gdy stoją przed punktem N.1) albo kolejny wolny numer (gdy stoją po ostatnim punkcie). README sceny podaje wtedy tytuł slajdu.

Spis scen modułu jest w `src/main/java/pl/training/workshop/mN/README.md`.

## Budowa sceny

```
workshop/m6/s07_state/
  README.md        teoria, sytuacja, kroki z uzasadnieniem, pułapki, testy, pytanie kontrolne
  *.java           kontrakt sceny: typy, przez które testy rozmawiają z każdym wariantem (nie zmieniaj)
  start/           kod wyjściowy
  step1/ … stepN/  gotowe kolejne kroki; ostatni krok to rozwiązanie
```

Testy są klasycznymi testami JUnit:

- **Klasa kontraktu.** Abstrakcyjna klasa `…ContractTest` opisuje zachowanie zwykłymi metodami `@Test`.
- **Podklasa na wariant.** Każdy wariant ma krótką podklasę (`StartTest`, `Step1Test`, …), która mówi tylko, jak utworzyć obiekt w danym kroku. Ten sam zestaw przechodzi dla start i dla każdego kroku, co dowodzi, że refaktoryzacja nie zmieniła zachowania.
- **Testy pułapek.** Każda pułapka opisana na slajdach ma osobny test, który pada po naiwnym ruchu.
- **Świadome zmiany zachowania.** Krok, który zmienia zachowanie (nowa reguła, walidacja, niemodyfikowalna kolekcja), ma dodatkowe testy w swojej podklasie. README nazywa taki krok wprost.

Ćwiczenie ma `start/` (tu pracuje uczestnik) i `solution/` (rozwiązanie wzorcowe). Testy są wspólne: `StartTest` i `SolutionTest`.

W README skrót ⌃⇧R oznacza uruchomienie w IntelliJ IDEA klasy testowej pod kursorem na macOS. Na Windows i Linuksie to Ctrl+Shift+F10.

## Wymagania

- Java 25 (pełne JDK, nie samo JRE: testy m5/s09 i m8/s05 kompilują kod w trakcie testu) i Maven,
- Node.js 22 lub nowszy (tylko dla skryptu warsztatu),
- Git.

Skrypt i testy działają na macOS, Linuksie i Windows.

## Skrypt warsztatu

Skrypt pozwala prowadzącemu przechodzić przez kroki sceny na żywo. Uruchamia się go z katalogu głównego repozytorium:

| System | Polecenie |
| --- | --- |
| macOS, Linux, Git Bash, WSL | `scripts/warsztat.sh list m6` |
| Windows (cmd, PowerShell) | `scripts\warsztat list m6` |

```bash
scripts/warsztat.sh list m6            # lista scen i kroków modułu (m1-m9)
scripts/warsztat.sh test m6/s07        # testy jednej sceny (albo całego modułu: test m6)
scripts/warsztat.sh next m6/s07        # następny krok wgrany do start
scripts/warsztat.sh prev m6/s07        # poprzedni krok
scripts/warsztat.sh jump m6/s07 2      # przejście od razu do kroku 2
scripts/warsztat.sh diff m6/s07 1 2    # co zmienia krok 2 względem kroku 1 (0 = start z repozytorium)
scripts/warsztat.sh status m6/s07      # który krok jest teraz w start
scripts/warsztat.sh reset m6/s07       # przywrócenie start do wersji z repozytorium
```

Komendy `next`, `jump` i `reset` korzystają z wersji zapisanej w Gicie, więc sceny muszą być w ostatnim commicie. Gdy w `start` leży już krok K (po `next` albo `jump`), `test` pomija `StartTest` i inne testy przypięte do wariantu `start`, bo opisują stan wyjściowy; ten sam kod sprawdza wtedy `StepKTest`. Sceny z sufiksem podaje się w pełnej postaci, np. `m3/s02a`.

## Wszystkie testy

```bash
mvn test                                          # wszystko
mvn test -Dtest='pl.training.workshop.m4.**'      # jeden moduł warsztatu
mvn test -Dtest='pl.training.exercises.m4.**'     # ćwiczenia jednego modułu
```

Testy wyniku wzorcowego (golden master) porównują wynik z plikami w `src/test/resources/approved/`. Gdy wynik się zmieni, test zapisuje obok plik `.received` i pokazuje różnice. Zatwierdzenie nowego wyniku to świadome podmienienie pliku, dopiero po przeczytaniu różnic.

## Strony HTML

Generator `scripts/warsztat-html` (komenda `scripts/warsztat.sh html`) pochodzi z poprzedniej wersji materiałów. Nie jest jeszcze dostosowany do nowego położenia prezentacji ani do nowych scen.
