# Refaktoryzacja kodu legacy - materiały

Szkolenie składa się z dwóch części:

| Część | Zawartość |
| --- | --- |
| [Slajdy](slajdy/refaktoryzacja-kodu-legacy-slajdy.html) | jedna prezentacja z całą teorią, którą można przeczytać samodzielnie, bez prowadzącego |
| Warsztat CineLegacy | krótkie sceny na kodzie starego systemu kina w trzech językach: [Java](warsztat/00-cinelegacy.html), [C#](warsztat-csharp/00-cinelegacy.html), [TypeScript](warsztat-typescript/00-cinelegacy.html) |

Slajd wyjaśnia ideę, a scena pokazuje ją krok po kroku: ponumerowane zmiany, kod przed i po, komentarz oraz test, który pilnuje zachowania. Dopisek „Warsztat: m4/s04” na slajdzie wskazuje odpowiednią scenę. Głównym językiem jest Java, a slajdy pokazują kod w Javie.

## Program szkolenia: slajdy i sceny

Numer slajdu to numer modułu i punktu programu, np. slajd 4.6 omawia Extract Class.

| Moduł programu | Slajdy | Sceny warsztatu | Przewodnik |
| --- | --- | --- | --- |
| 1. Wprowadzenie do pracy z kodem legacy | 1.1-1.7 | tylko teoria | - |
| 2. Fundamenty refaktoryzacji | 2.1-2.8 | m2/s01-s02, m4/s00, m7/s01 | [Java](warsztat/przewodnik/02-testy-jako-siatka-bezpieczenstwa.html), [C#](warsztat-csharp/przewodnik/02-testy-jako-siatka-bezpieczenstwa.html), [TS](warsztat-typescript/przewodnik/02-testy-jako-siatka-bezpieczenstwa.html) |
| 3. Zasady dobrego projektowania | 3.1-3.5 | m3/s01-s16 | [Java](warsztat/przewodnik/03-zasady-dobrego-projektowania.html), [C#](warsztat-csharp/przewodnik/03-zasady-dobrego-projektowania.html), [TS](warsztat-typescript/przewodnik/03-zasady-dobrego-projektowania.html) |
| 4. Podstawowe refaktoryzacje | 4.1-4.10 | m4/s00-s12 | [Java](warsztat/przewodnik/04-podstawowe-refaktoryzacje.html), [C#](warsztat-csharp/przewodnik/04-podstawowe-refaktoryzacje.html), [TS](warsztat-typescript/przewodnik/04-podstawowe-refaktoryzacje.html) |
| 5. Refaktoryzacje hierarchii klas | 5.1-5.7 | m5/s01-s16 | [Java](warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.html), [C#](warsztat-csharp/przewodnik/05-refaktoryzacje-hierarchii-klas.html), [TS](warsztat-typescript/przewodnik/05-refaktoryzacje-hierarchii-klas.html) |
| 6. Refaktoryzacje do wzorców projektowych | 6.1-6.16 | m6/s01-s20 | [Java](warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html), [C#](warsztat-csharp/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html), [TS](warsztat-typescript/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html) |
| 7. Zaawansowane refaktoryzacje | 7.1-7.13 | m7/s01-s15 | [Java](warsztat/przewodnik/07-zaawansowane-refaktoryzacje.html), [C#](warsztat-csharp/przewodnik/07-zaawansowane-refaktoryzacje.html), [TS](warsztat-typescript/przewodnik/07-zaawansowane-refaktoryzacje.html) |
| 8. Strategie i dobre praktyki | 8.1-8.6 | m8/s01-s13 | [Java](warsztat/przewodnik/08-strategie-i-dobre-praktyki.html), [C#](warsztat-csharp/przewodnik/08-strategie-i-dobre-praktyki.html), [TS](warsztat-typescript/przewodnik/08-strategie-i-dobre-praktyki.html) |
| 9. Rozszerzenie: od monolitu spaghetti do modułów (granice, DDD, jedna baza) | 9.1-9.10 | m9/s01-s06 | [Java](warsztat/przewodnik/09-od-monolitu-do-modulow.html), [C#](warsztat-csharp/przewodnik/09-od-monolitu-do-modulow.html), [TS](warsztat-typescript/przewodnik/09-od-monolitu-do-modulow.html) |

Dokładne powiązanie każdej sceny ze slajdami zawiera macierz na stronie startowej warsztatu. Sceny to menu: prowadzący wybiera te, które pasują do grupy, a przewodnik proponuje ścieżkę krótką i pełną.

## Jak porównywać zmiany w kodzie

1. **W przewodniku:** każdy krok ma blok „Przed”, blok „Po” i komentarz „Co powiedzieć”.
2. **W terminalu:** skrypt pokazuje różnicę między krokami w kolorach.
3. **W IDE:** katalogi `start`, `step1`, `step2` leżą obok siebie, więc można je porównać wbudowanym narzędziem.

```bash
scripts/warsztat.sh list m4              # sceny modułu i ich kroki
scripts/warsztat.sh diff m4/s04 0 1      # co zmienia krok 1 względem kodu wyjściowego
scripts/warsztat.sh next m4/s04          # wstaw następny krok do start
scripts/warsztat.sh test m4/s04          # testy sceny
scripts/warsztat.sh reset m4/s04         # przywróć kod wyjściowy
```

W systemie Windows zamiast `scripts/warsztat.sh` użyj `scripts\warsztat`, np. `scripts\warsztat list m4`. Język wybiera opcja `--lang java|cs|ts` przed komendą.

## Generowanie stron

Strony HTML (także ta) powstają z plików `md/` poleceniem `scripts/warsztat.sh html` (wymaga Node.js).
