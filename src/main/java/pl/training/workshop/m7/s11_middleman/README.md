# Moduł 7, scena s11. Remove Middle Man - fasada kina

**Technika:** Remove Middle Man (odwrotność Hide Delegate), Move Function do klienta, Safe Delete · **Slajd:** 7.12
**Kod:** `start/CinemaFacade.java` (klienci: `start/SeatBadge.java`, `start/DailyBoard.java`) · **Test:** `scripts/warsztat.sh test m7/s11` (albo ⌃R w IntelliJ na `S11EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s11”

## Teoria

Prawo Demeter ogranicza, z kim rozmawia metoda: z własnym obiektem, parametrami, obiektami, które sama utworzyła, i swoimi polami. Refaktoryzacja **Hide Delegate** dodaje metodę, która sama przechodzi do obiektu dalej, więc klient nie zna struktury. Stosowana zbyt często produkuje **pośrednika (Middle Man)**: klasę, której większość metod tylko przekazuje wywołanie z tymi samymi argumentami. Każda nowa operacja delegata wymaga nowej metody w pośredniku, a czytelnik przechodzi przez dwie klasy, żeby zobaczyć działanie.

**Remove Middle Man** to ruch odwrotny: klienci rozmawiają z delegatem bezpośrednio. Kolejność: sprawdź każdą metodę pośrednika, przenieś to, co robi więcej niż delegowanie, tam, gdzie jest potrzebne, przełączaj klientów po jednym, usuń pośrednika, gdy nie ma klientów.

Pośrednik może pełnić niewidoczne zadania: uprawnienia, transakcje, logi, ponawianie, cache, tłumaczenie wyjątków na wartości. Usunięcie bez przeniesienia tych zadań zmienia zachowanie. Bywa też potrzebny jako fasada na granicy modułu albo jako szew w testach. Właściwy kierunek (ukryć czy usunąć) może się zmieniać w czasie życia kodu.

## Sytuacja

`CinemaFacade` stoi między klientami a `ScreeningCatalog`. `title`, `format` i `screenings` tylko delegują. `freeSeats` robi coś więcej:

```java
public int freeSeats(String id) {
    try {
        return catalog.freeSeats(id);
    } catch (NoSuchElementException e) {
        return 0;   // nieznany seans wygląda jak wyprzedany
    }
}
```

`SeatBadge` polega na tym tłumaczeniu: dla nieznanego seansu pokazuje "WYPRZEDANE". `DailyBoard` korzysta tylko z `screenings()`.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s11 0 1` (0 = start).

1. **Pośrednik staje się czystym forwarderem (`step1`).** Tłumaczenie wyjątku na 0 przenosimy do prywatnej `freeSeats()` w `SeatBadge`, a `CinemaFacade.freeSeats` deleguje 1:1.
   **Dlaczego:** zachowanie trafia do jedynego klienta, który go potrzebuje. Bezpieczne tylko dlatego, że Find Usages pokazał jednego wywołującego.
2. **Pierwszy klient rozmawia z katalogiem (`step2`).** `SeatBadge` dostaje `ScreeningCatalog` zamiast `CinemaFacade`.
   **Dlaczego:** jeden klient na krok, test po każdym przełączeniu.
3. **Ostatni klient i Safe Delete fasady (`step3`).** `DailyBoard` woła `catalog.all()`, a `CinemaFacade` znika.
   **Dlaczego:** pośrednik bez klientów to martwy kod.

## Na co uważać

- Usunięcie fasady bez sprawdzenia, co robi: nieznany seans zacząłby rzucać wyjątek na plakietce.
- Przeniesienie tłumaczenia wyjątku do katalogu: zmieniłoby zachowanie dla wszystkich innych klientów katalogu.
- Zmiana `CinemaFacade.freeSeats` w kroku 1, gdy pośrednik ma więcej klientów tej metody: to byłaby zmiana kontraktu dla nich.
- Usunięcie fasady, która jest granicą modułu: odsłania szczegóły, które powinny zostać ukryte.

## Testy

- `S11EquivalenceTest.clientsSeeTheSameThing` - obaj klienci w start i każdym kroku: seans z wolnymi miejscami, wyprzedany i nieznany ("nieznany seans wyglada jak wyprzedany", historyczne zachowanie).
- `S11EquivalenceTest.catalogItselfRejectsUnknownScreening` - przypomina, że sam katalog rzuca wyjątek, więc tłumaczenie musi gdzieś zostać.

## Efekt

W `step3` klienci rozmawiają z `ScreeningCatalog` bezpośrednio, a jedyne zachowanie dawnego pośrednika żyje w kliencie, który go potrzebuje. Nowa operacja katalogu nie wymaga już nowej metody w fasadzie. Gdy kiedyś pojawi się prawdziwe zadanie dla pośrednika (np. cache), wrócimy do Hide Delegate.
