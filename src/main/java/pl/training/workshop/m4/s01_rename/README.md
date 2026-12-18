# Moduł 4, scena s01. Rename - nazwy, które żyją poza Javą

**Technika:** Rename (Rename Variable, Change Function Declaration w wariancie migracyjnym) · **Slajd:** 4.4
**Kod:** `start/SalesReport.java`, `start/ReportJob.java` · **Test:** `scripts/warsztat.sh test m4/s01` (albo ⌃R w IntelliJ na `S01EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s01”

## Teoria

Nazwa jest najczęściej czytaną dokumentacją kodu. Dobra nazwa mówi, jaką rolę element pełni w danym miejscu (`linesByTitle`), a nie jaki ma typ (`m`, `map`) ani jak działa (`calc2`). Rename w IDE działa na symbolach: zmienia deklarację i wszystkie odwołania, a pomija teksty, które tylko wyglądają tak samo.

Koszt zmiany nazwy zależy od jej zasięgu. Zmienna lokalna i metoda prywatna to ruch bez ryzyka. Nazwa publiczna, a zwłaszcza nazwa, którą zna ktoś spoza Javy (konfiguracja, refleksja, JSON, kolumna w bazie, nagłówek pliku), jest kontraktem. Takiej nazwy IDE nie widzi jako użycia, więc sam Rename ją psuje. Potrzebna jest strategia migracji: stara nazwa zostaje jako delegat, a kontrakt zewnętrzny odcinamy od nazwy w kodzie.

Dlatego kolejność jest stała: najpierw nazwy lokalne, potem prywatne, na końcu publiczne i zewnętrzne.

## Sytuacja

`SalesReport.calc2(List<Sale> s, boolean flag)` składa CSV dla dystrybutora. Zmienne nazywają się `m`, `x`, `l`, `b`, a wiersz to `Line(String t, int n, BigDecimal d)`. Dwie nazwy żyją poza Javą:

- `ReportJob` bierze nazwę metody z konfiguracji (`report.method=calc2`) i woła ją refleksją. W produkcji ta konfiguracja leży na serwerze, poza repozytorium.
- `header()` składa pierwszy wiersz CSV z nazw komponentów rekordu `Line`, więc nazwy pól w Javie są jednocześnie nagłówkiem pliku dla dystrybutora.

```java
Method method = SalesReport.class.getMethod(config.getProperty("report.method"), ...); // ReportJob
Arrays.stream(Line.class.getRecordComponents()).map(RecordComponent::getName)...      // header()
```

Kto zrobi po prostu ⇧F6 na `calc2` albo na `t`, dostanie zielony kompilator i zepsute zadanie nocne albo zmieniony plik dla klienta.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s01 0 1` (0 = start).

1. **Rename zmiennych lokalnych i parametrów (`step1`).** `s` na `sales`, `flag` na `onlineOnly`, `m` na `linesByTitle`, `x` na `sale`, `l` na `previous` i `line`, `b` na `csv`, `v` na `values`, `c` na `component`.
   **Dlaczego:** zasięg lokalny, więc IDE robi to w stu procentach bezpiecznie, a lepsze nazwy ułatwiają czytanie przed trudniejszymi ruchami. Nazwy parametrów nie należą do tego, czego szuka `getMethod`, więc `ReportJob` działa dalej.
2. **Rename metody z delegatem (`step2`).** Treść metody dostaje nazwę `revenueCsv`, a `calc2` zostaje jako jednolinijkowy delegat z `@Deprecated` i opisem powodu.
   **Dlaczego:** zwykły Rename zmieniłby wywołania w Javie, ale nie tekst w konfiguracji, i `everyStepRunsTheConfiguredJob` zrobiłby się czerwony (`NoSuchMethodException: calc2`). Konfiguracji na serwerach nie zmienimy w tym samym commicie, więc stara nazwa żyje, dopóki ktoś jej używa.
3. **Odcięcie formatu CSV, potem Rename komponentów (`step3`).** Refleksyjne `header()` zastępuje jawna stała `CSV_HEADER = "t;n;d"`, a `row()` skleja wiersz jawnie. Dopiero teraz `t`, `n`, `d` zmieniają nazwy na `title`, `tickets`, `revenue`.
   **Dlaczego:** dopóki nagłówek był liczony z nazw w Javie, każdy Rename komponentu zmieniał plik dla dystrybutora (`title;n;d`). Po odcięciu nazwa w kodzie i nazwa w kontrakcie to dwie osobne rzeczy. W tym kroku są dwa ruchy, więc test uruchamiamy po każdym z nich.

## Na co uważać

- Wyszukiwanie tekstu w repozytorium pomaga, ale nie widzi plików poza projektem ani nazw składanych dynamicznie (`"calc" + version`).
- Delegat `calc2` wygląda na martwy kod, bo Find Usages nie pokaże wywołania przez refleksję. Usunięcie go „bo nikt nie woła” psuje zadanie nocne.
- Inne miejsca, w których nazwa jest kontraktem: klucze JSON (Jackson), kolumny ORM, szablony, nazwy beanów, logi czytane przez monitoring. Tam pomaga jawne odcięcie nazwy, np. `@JsonProperty`, `@Column(name = ...)`.

## Testy

- `S01EquivalenceTest` - dwa wyjścia raportu dla każdego wariantu: CSV z wywołania w Javie (wszystkie sprzedaże, pusta lista) i CSV z zadania uruchamianego z konfiguracji (`report.method=calc2`, tylko online). Drugi test łapie naiwny Rename metody.
- `S01RenameLimitsTest` - pokazuje granice Rename: refleksja na rekordzie z `step3` dałaby nagłówek `title;tickets;revenue` (dlatego jest `CSV_HEADER`), a `step3` musi mieć zarówno `calc2`, jak i `revenueCsv`.

## Efekt

W `step3` wszystkie nazwy mówią o roli (`revenueCsv`, `onlineOnly`, `linesByTitle`, `Line.revenue`), a oba kontrakty zewnętrzne zostały zachowane jawnie: nazwa metody przez delegat, nagłówek CSV przez stałą. Na później zostaje usunięcie `calc2`, gdy konfiguracja na serwerach przejdzie na `revenueCsv`.
