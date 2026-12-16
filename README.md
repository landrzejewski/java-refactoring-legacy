# Refaktoryzacja kodu legacy

Materiały szkoleniowe: jedna prezentacja do samodzielnego czytania i warsztat CineLegacy w Javie, C# i TypeScripcie.

| Co | Gdzie |
| --- | --- |
| strona główna materiałów | `src/main/resources/html/index.html` (otwórz w przeglądarce) |
| prezentacja | `src/main/resources/html/slajdy/refaktoryzacja-kodu-legacy-slajdy.html`, źródło: `src/main/resources/md/slides/` |
| przewodniki warsztatu (kod przed i po z komentarzem) | `src/main/resources/html/warsztat*/`, źródła: `src/main/resources/md/warsztat*/przewodnik/` |
| zadania dla uczestników | `src/main/resources/md/warsztat*/zadania/` |
| warsztat w Javie (wersja główna) | `src/main/java/pl/training/workshop`, testy: `src/test/java/pl/training/workshop` |
| warsztat w C# | `csharp/` |
| warsztat w TypeScripcie | `typescript/` |

Program szkolenia i powiązanie slajdów ze scenami opisuje strona główna materiałów.

## Wymagania

- Java 25 i Maven (wersja główna),
- .NET SDK 10 (wersja C#),
- Node.js 22 lub nowszy (wersja TypeScript, skrypt warsztatu i generowanie stron),
- Git.

Skrypty i testy są przygotowane dla systemów macOS, Linux i Windows.

## Skrypt warsztatu

Każda scena ma kod wyjściowy (`start`), gotowe kolejne kroki (`step1`, `step2`, ...) i testy, które sprawdzają zachowanie po każdym kroku. Skrypt uruchamia się z katalogu głównego repozytorium:

| System | Polecenie |
| --- | --- |
| macOS, Linux, Git Bash, WSL | `scripts/warsztat.sh list m6` |
| Windows (cmd, PowerShell) | `scripts\warsztat list m6` |

```bash
scripts/warsztat.sh list m6            # lista scen i kroków modułu (m2-m9)
scripts/warsztat.sh test m6/s08        # testy jednej sceny
scripts/warsztat.sh next m6/s08        # następny krok wgrany do start
scripts/warsztat.sh prev m6/s08        # poprzedni krok
scripts/warsztat.sh jump m6/s08 2      # przejście od razu do kroku 2
scripts/warsztat.sh diff m6/s08 1 2    # co zmienia krok 2 względem kroku 1 (0 = start z repozytorium)
scripts/warsztat.sh status m6/s08      # który krok jest teraz w start
scripts/warsztat.sh reset m6/s08       # przywrócenie start do wersji z repozytorium
```

Język wybiera opcja `--lang java|cs|ts` przed komendą, np. `scripts/warsztat.sh --lang cs test m6/s08`. Bez niej skrypt używa ostatnio wybranego języka, a na początku Javy. Komendy `next`, `jump` i `reset` korzystają z wersji zapisanej w Gicie, więc sceny muszą być w ostatnim commicie.

## Wszystkie testy

```bash
mvn test                                     # Java
cd csharp && dotnet test                     # C#
cd typescript && npm ci && npm test          # TypeScript
```

## Generowanie stron HTML

Strony i prezentacja powstają z plików `src/main/resources/md`:

```bash
scripts/warsztat.sh html
```
