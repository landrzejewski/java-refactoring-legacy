# Moduł 7, scena s10. Remove Boolean Method Parameters - migracja API

**Technika:** Remove Boolean Method Parameters (Fowler, wyd. 2: Remove Flag Argument), enum zamiast flagi, okres przejściowy z `@Deprecated`, Safe Delete · **Slajd:** 7.11
**Kod:** `start/TicketService.java` (klienci: `start/MobileApp.java`, `start/BoxOfficeTerminal.java`) · **Test:** `scripts/warsztat.sh test m7/s10` (albo ⌃R w IntelliJ na `S10EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s10”

## Teoria

Parametr logiczny, który decyduje, którą ścieżką pójdzie metoda, to sprzężenie przez sterowanie (control coupling): wywołujący musi znać wnętrze wywoływanego. Fowler nazywa go argumentem-flagą. Wywołanie `book(..., true, false)` nie mówi, co znaczą wartości, dwa argumenty tego samego typu można zamienić miejscami bez błędu kompilacji, a każda flaga podwaja liczbę ścieżek do przetestowania.

Rozwiązanie zależy od roli parametru. Flaga, która **wybiera wariant działania**, staje się osobnymi metodami o nazwach wariantów. Wartość, która **opisuje pojęcie z domeny** i może mieć więcej stanów, staje się typem wyliczeniowym. **Dana od użytkownika** (np. zgoda marketingowa, zaznaczone pole formularza) może zostać booleanem albo być tłumaczona na typ na granicy systemu. Nie każdy boolean jest zapachem.

Zmiana publicznego API idzie przez okres przejściowy: nowe metody obok starej, stara `@Deprecated` i deleguje, klienci migrują po jednym, a gdy kompilator nie zgłasza już ostrzeżeń, stara metoda znika (Safe Delete). W bibliotece dla innych zespołów usunięcie łamie zgodność binarną i ogłasza się je z wyprzedzeniem.

## Sytuacja

`TicketService.book(title, format, seats, boolean online, boolean ownGlasses)` ma dwóch klientów:

```java
tickets.book(title, format, seats, true, false);                // MobileApp
tickets.book(title, format, seats, false, customerHasGlasses);  // BoxOfficeTerminal
```

`online` wybiera kanał (opłata 2.00 za bilet i napis "online" albo "kasa"). `ownGlasses` opisuje klienta (czy płaci 3.00 za okulary 3D). To dwie różne role i każda wymaga innego ruchu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s10 0 1` (0 = start).

1. **Jawne metody dla kanału, stara metoda `@Deprecated` (`step1`).** `bookOnline(...)` i `bookAtBoxOffice(...)`, wewnątrz prywatny enum `Channel`. Stara metoda deleguje.
   **Dlaczego:** kanał to wybór wariantu, więc nazwa metody mówi, co się stanie. Klienci się kompilują, a 2 ostrzeżenia `[deprecation]` są listą do migracji.
2. **Druga flaga jako typ (`step2`).** W nowych metodach `ownGlasses` zastępuje enum `Glasses { OWN, RENTED }`. Stara metoda tłumaczy boolean na `Glasses`.
   **Dlaczego:** okulary to wartość, nie wariant. Cztery metody na każdą kombinację (a przy trzeciej fladze osiem) nie rozwiązałyby problemu.
3. **Migracja klientów (`step3`).** `MobileApp` woła `bookOnline(..., Glasses.RENTED)`, `BoxOfficeTerminal` tłumaczy `customerHasGlasses` na `Glasses` i woła `bookAtBoxOffice`.
   **Dlaczego:** wywołania czyta się bez zaglądania do sygnatury. `customerHasGlasses` zostaje booleanem, bo to dana z formularza, tłumaczona w jednym miejscu.
4. **Safe Delete starej metody (`step4`).** Ostrzeżeń już nie ma, więc `book(..., boolean, boolean)` znika.
   **Dlaczego:** okres przejściowy ma koniec. Bez niego dwa równoległe API zostają w kodzie na zawsze.

## Na co uważać

- Metoda na każdą kombinację flag zamiast metod dla wariantu i typu dla wartości.
- Usuwanie booleana, który jest daną (`customerHasGlasses`), w każdej warstwie systemu.
- Usunięcie starej metody, zanim kompilator przestanie zgłaszać jej użycia.
- W bibliotece publicznej Safe Delete łamie zgodność binarną: koniec okresu przejściowego ogłasza się z nową wersją główną.

## Testy

- `S10EquivalenceTest.clientsSeeTheSamePrices` - obaj klienci widzą te same ceny i teksty w start i każdym kroku (IMAX, 3D z okularami i bez).
- `S10EquivalenceTest.oldFlagApiStillWorksDuringMigration` - stara metoda daje te same wyniki dla wszystkich czterech kombinacji flag, dopóki istnieje (start do kroku 3).

## Efekt

`step4/TicketService` ma API, które mówi, co robi: `bookOnline` albo `bookAtBoxOffice`, z wartością `Glasses`. Nowy kanał to nowa metoda, nowy wariant okularów to nowa stała, a żaden klient nie przekazuje już gołego `true`.
