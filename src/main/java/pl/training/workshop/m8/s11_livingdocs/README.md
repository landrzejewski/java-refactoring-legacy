# Moduł 8, scena s11. Dokumentacja żywa kontra historyczna

**Technika:** dokumentacja żywa (living documentation): dokument generowany z kodu i test zgodności · **Slajd:** 8.4
**Kod:** `start/Routing.java`, `start/ROUTING.md` · **Test:** `scripts/warsztat.sh test m8/s11` (albo ⌃R w IntelliJ na `S11SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s11”

## Teoria

Dokumentacja dzieli się na historyczną i bieżącą. Historyczna, jak ADR (scena s07), opisuje stan wiedzy z określonego momentu i z założenia się nie zmienia. Bieżąca, na przykład opis tras w migracji, lista punktów końcowych API czy diagram zależności, opisuje stan obecny i dezaktualizuje się z każdą zmianą kodu.

Dokument bieżący pisany ręcznie rozchodzi się z kodem, bo nic nie sygnalizuje rozbieżności. Dokumentacja żywa (Cyrille Martraire) utrzymuje zgodność na jeden z dwóch sposobów: dokument powstaje z kodu, który jest źródłem prawdy, albo test porównuje dokument z kodem i zatrzymuje build, gdy się różnią. Najpewniej działa połączenie obu.

W migracjach przyrostowych dokumentacja bieżąca obejmuje też elementy przejściowe: przełączniki, reguły kierowania ruchem, podwójne zapisy. Każdy z nich dostaje właściciela i warunek usunięcia. Uzasadnień decyzji nie wpisuje się do dokumentu generowanego, bo znikną przy następnej regeneracji.

## Sytuacja

`start.Routing.routes()` to routing fasady Strangler Fig (scena s02) zapisany w kodzie. Obok leży ręcznie pisany `start/ROUTING.md`:

```text
| Operacja | Obsługuje |
| --- | --- |
| book | new |
| report | legacy |
```

Kod mówi co innego: raport obsługuje już nowy moduł, a dochodzi operacja `cancel`, wciąż w legacy. Test `startDocumentationHasDriftedFromCode` wypisuje rozjazd: `report: dokument mowi legacy, kod mowi new` i `cancel: brak w dokumencie`. Dokument nie mówi też, kto odpowiada za trasę do legacy ani kiedy zniknie.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s11 0 1` (0 = start).

1. **Dokument generowany z kodu (`step1`).** Klasa `RoutingDoc`: `render` buduje tabelę Markdown z `Routing.routes()`, `location` wylicza ścieżkę `ROUTING.md` z pakietu klasy, a `main` zapisuje plik. Uruchamiamy `RoutingDoc.main` z katalogu głównego repozytorium (⌃⇧R) i wygenerowany plik zastępuje ręczny.
   **Dlaczego:** `Routing` jest jedynym źródłem prawdy, a test `step1DocumentIsGeneratedFromCode` porównuje zapisany plik z wygenerowanym przy każdym buildzie. Ręczna edycja albo zapomniana regeneracja kończą się czerwonym testem.
2. **Architektura przejściowa w dokumencie (`step2`).** Rekord `Route` dostaje pola `owner` i `removeWhen` (Change Signature), `routes` je uzupełnia, a `render` dopisuje dwie kolumny. Ponownie uruchamiamy `RoutingDoc.main`.
   **Dlaczego:** każda trasa ma właściciela, a trasa do legacy ma warunek usunięcia. Dokument mówi, co działa dziś i kiedy to zniknie. Odpowiedź na pytanie "dlaczego" zostaje w ADR.

## Na co uważać

- Ręczna edycja wygenerowanego pliku: przy następnej regeneracji zniknie, a do tego czasu test będzie czerwony.
- Generator bez testu zgodności: plik i tak się zestarzeje, bo ktoś zapomni go uruchomić.
- Uzasadnienia decyzji wpisane do dokumentu żywego znikną przy regeneracji. Ich miejsce jest w ADR.
- `RoutingDoc.main` i testy czytają pliki względem katalogu roboczego, więc uruchamia się je z katalogu głównego repozytorium. Ścieżka liczona z pakietu sprawia, że generator działa też po skopiowaniu kroku do `start`.

## Testy

- `S11EquivalenceTest` - praca nad dokumentacją nie zmienia routingu: `book` i `report` idą do `new`, `cancel` do `legacy` w start i obu krokach.
- `S11SolutionTest` - start ma dokument rozjechany z kodem (test dokumentujący stan startowy), w krokach 1 i 2 zapisany `ROUTING.md` jest identyczny z wygenerowanym, każda trasa ma właściciela, a trasa do legacy kryterium usunięcia, a ścieżka dokumentu wynika z pakietu.

## Efekt

`ROUTING.md` powstaje z kodu i jest sprawdzany przy każdym buildzie, więc nie może po cichu kłamać. Każda trasa pokazuje właściciela i warunek usunięcia, a historia decyzji zostaje tam, gdzie jej miejsce: w ADR.
