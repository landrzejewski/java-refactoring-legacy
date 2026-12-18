# Moduł 8. Strategie i dobre praktyki - warsztat CineLegacy

Jedenaście małych scen w domenie kina CineLegacy. Moduły 4-7 pokazywały przekształcenia pojedynczych metod i klas. Tu chodzi o zmiany, które trwają tygodnie, obejmują większe fragmenty systemu i są prowadzone wtedy, gdy system działa produkcyjnie, a nad kodem pracuje zespół: przyrostowa wymiana implementacji, porządki przy okazji zadań, zmiany gotowe do przeglądu, dokumentowanie decyzji, bramka jakości, wdrożenie etapowe i migracja danych.

## Teoria

**Zmiana przyrostowa zamiast przepisania.** Przepisanie systemu buduje nową wersję obok starej i przełącza wszystko w jednym momencie: przez cały czas budowy nikt nie ma z tego korzyści, a reguły, których nikt nie opisał, wychodzą na jaw dopiero po przełączeniu. Zmiana przyrostowa zastępuje stary kod po kawałku, a każdy kawałek trafia na produkcję. Cztery techniki: Branch by Abstraction wewnątrz aplikacji (s01), Strangler Fig na granicy systemu (s02), Parallel Run obok istniejącej implementacji (s03, s04) i Expand and Contract w danych (s10).

**Każda migracja ma te same elementy (slajd 8.1).** Szew (gdzie kod wybiera starą albo nową ścieżkę), przełącznik (kto i jak zmienia wybór), sygnał poprawności (po czym poznamy, że nowa ścieżka działa), okno wycofania (do kiedy powrót jest bezpieczny) i usunięcie elementów przejściowych. Ostatni element jest najczęściej pomijany, a migracja kończy się dopiero wtedy, gdy z kodu zniknie stara ścieżka, przełącznik i kod pomocniczy. Dlatego wiele scen kończy się krokiem Safe Delete i testem, który sprawdza, że stary kod naprawdę zniknął.

**Refaktoryzacja i migracja to różne rodzaje pracy.** Wydzielenie starego kodu za abstrakcją, port efektów albo zmiana sygnatury nie zmieniają zachowania i potwierdza je test równoważności. Przełączenie na nową implementację, poprawka błędu znalezionego w cieniu czy nowa reguła biznesowa zmieniają zachowanie celowo i potrzebują własnego dowodu: testu kontraktu, raportu rozbieżności, testu różnicowego. Każdy zestaw zmian ma jedną intencję (s06), a porządki przy okazji zadania nie zmieniają zachowania (s05).

**Dokumentacja i narzędzia też są kodem.** Decyzję o trwałych skutkach zapisuje się w ADR, a regułę z ADR zamienia w test architektury (s07). Dokument opisujący stan bieżący powstaje z kodu i jest sprawdzany testem (s11). Lista kontrolna jakości staje się wykonywalną bramką (s08).

**Ryzyko wdrożenia i danych.** Wdrożenie oddziela się od wydania: nowy kod trafia na produkcję wyłączony, a jawna polityka decyduje, kto i kiedy go dostaje (s09). Flaga cofa kod, ale nie cofa danych zapisanych w nowym formacie, dlatego zmiana danych idzie krokami zgodnymi wstecz (s10).

## Jak pracować ze sceną

```
m8/s01_branchbyabstraction/
  README.md     opis sceny: teoria, sytuacja, kroki, pułapki, testy
  *.java        typy wspólne sceny (dane wejściowe, wspólna baza, reguły), z których korzystają wszystkie kroki
  start/        kod wyjściowy z problemem - tu pracujesz
  step1..stepN/ gotowy stan po każdym kroku (kompletna kopia, nie łatka)
src/test/java/pl/training/workshop/m8/s01_branchbyabstraction/
  S01EquivalenceTest  start i wszystkie kroki zachowują się tak samo tam, gdzie powinny
  S01SolutionTest     dowód strategii; testy start... dokumentują problem w start
```

1. Przeczytaj `README.md` sceny i uruchom jej testy: `scripts/warsztat.sh test m8/s01` (Windows: `scripts\warsztat test m8/s01`) albo ⌃R w IntelliJ na klasie testu.
2. Wykonuj kroki na pakiecie `start`, po każdym uruchom test. Gdy zrobi się czerwony, cofnij ruch, zamiast go naprawiać.
3. Porównaj swój wynik z gotowym krokiem: `scripts/warsztat.sh diff m8/s01 0 1` (0 = `start`, `--word` podświetla zmiany w linii).
4. Prowadzący może wstawić gotowy krok do `start`: `next m8/s01`, `prev`, `jump m8/s01 2`, a po scenie `reset m8/s01`.

W tym module część testów dokumentuje stan startowy ("start wysyła dwa maile", "start narusza ADR"). Gdy naprawisz `start`, zrobią się czerwone, a to znaczy, że zadanie jest zrobione. Sceny s07, s08, s10 i s11 czytają pliki źródłowe sceny, więc testy uruchamia się z katalogu głównego repozytorium. Próbki `s08_qualitygate/sample/*` to dane testowe z ustalonymi numerami linii: nie edytuj ich.

Wszystkie sceny modułu naraz: `scripts/warsztat.sh test m8`. Ten sam warsztat w C# i TypeScript: `scripts/warsztat.sh --lang cs ...`, `--lang ts ...`.

## Spis

| Scena | Temat | Techniki | Kroki | Test |
| --- | --- | --- | --- | --- |
| s01 | [s01_branchbyabstraction](s01_branchbyabstraction/README.md) Cennik wklejony w potwierdzenie rezerwacji, bez szwu | Branch by Abstraction: Extract Method, Move Method, Extract Interface, przełącznik, Safe Delete | 4 | `S01EquivalenceTest`, `S01SolutionTest` |
| s02 | [s02_stranglerfig](s02_stranglerfig/README.md) Stary system wystawiony klientom wprost | Strangler Fig: fasada 1:1, przejmowanie operacji, Safe Delete | 4 | `S02EquivalenceTest`, `S02SolutionTest` |
| s03 | [s03_parallelrun](s03_parallelrun/README.md) Nowy kalkulator, którego nikt nie porównał z produkcją | Parallel Run, raport rozbieżności, tryb migracji | 4 | `S03EquivalenceTest`, `S03SolutionTest` |
| s04 | [s04_shadowlimits](s04_shadowlimits/README.md) Cień, który wysyła drugi mail i obciąża kartę drugi raz | Extract Interface (port efektów), przechwycenie efektów, Separate Query from Modifier | 3 | `S04EquivalenceTest`, `S04SolutionTest` |
| s05 | [s05_boyscout](s05_boyscout/README.md) Wydruk biletu i pokusa "posprzątam wszystko" | Boy Scout Rule: Rename, Extract Method, `String.join`; antyprzykład | 2 | `S05EquivalenceTest`, `S05SolutionTest` |
| s06 | [s06_reviewableseries](s06_reviewableseries/README.md) "Tani wtorek" w jednym commicie z porządkami | seria commitów: Extract Method, Change Signature, nowa reguła | 3 | `S06EquivalenceTest`, `S06SolutionTest` |
| s07 | [s07_adr](s07_adr/README.md) Cennik łamie zaakceptowany ADR | ADR, test architektury, Change Signature, Money | 2 | `S07EquivalenceTest`, `S07SolutionTest` |
| s08 | [s08_qualitygate](s08_qualitygate/README.md) Bramka jakości, która niczego nie sprawdza | wykonywalne kryteria jakości: skan, kompilator, pokrycie, testy | 4 | `S08EquivalenceTest`, `S08SolutionTest` |
| s09 | [s09_stagedrollout](s09_stagedrollout/README.md) Nowy proces płatności "na flagę" w kodzie | polityka wdrożenia: Extract Class, procent z CRC32, wyłącznik awaryjny | 3 | `S09EquivalenceTest`, `S09SolutionTest` |
| s10 | [s10_expandcontract](s10_expandcontract/README.md) Nowy format danych bez utraty drogi powrotu | Expand and Contract: dual write, fallback, backfill, contract | 4 | `S10EquivalenceTest`, `S10SolutionTest` |
| s11 | [s11_livingdocs](s11_livingdocs/README.md) Ręczny opis routingu, który rozjechał się z kodem | dokumentacja żywa: generator i test zgodności | 2 | `S11EquivalenceTest`, `S11SolutionTest` |

## Sugerowana kolejność

**Ścieżka krótka (około 80 min):** s01 → s03 → s04 → s06 → s08 → s10. Pełny łuk: szew, weryfikacja w cieniu, bezpieczeństwo efektów, zmiany do przeglądu, narzędzia i dane.

**Ścieżka pełna (około 125 min):** s01 → s02 → s03 → s04 (strategie migracji), s05 → s06 (porządki i przegląd), s07 → s11 (decyzje i dokumentacja), s08 (bramka jakości), s09 → s10 (wdrożenie i dane).

Sceny są niezależne, ale kilka korzysta z siebie nawzajem: s04 zaczyna tam, gdzie kończy się teza s03 (cień jest bezpieczny tylko dla czystych obliczeń), s11 dokumentuje routing fasady z s02, a s07 i s11 razem pokazują podział na dokumentację historyczną i żywą.
