# Moduł 8, scena s10. Expand and Contract - format danych rezerwacji

**Technika:** Expand and Contract (Parallel Change): dual write, odczyt z fallbackiem, backfill, contract · **Slajd:** 8.6
**Kod:** `start/BookingRepository.java` · **Test:** `scripts/warsztat.sh test m8/s10` (albo ⌃R w IntelliJ na `S10SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s10”

## Teoria

Wycofanie wdrożenia przywraca poprzednią wersję kodu, ale nie przywraca danych. Jeśli nowa wersja zapisała dane w formacie, którego stara nie rozumie, powrót do starego kodu nie naprawi systemu. Do tego w czasie wdrożenia stara i nowa wersja działają jednocześnie na tej samej bazie. Każda zmiana formatu danych musi więc być zgodna z wersją, która działa tuż przed nią i tuż po niej.

Expand and Contract (rozszerz i zwęź, Parallel Change) rozkłada niezgodną zmianę na kroki zgodne wstecz: najpierw nowe pole obok starego i zapis do obu (expand), potem odczyt z nowego z powrotem do starego, potem uzupełnienie starych wierszy (backfill), a na końcu koniec zapisu do starego i usunięcie starego kodu (contract). Do backfillu włącznie wycofanie jest bezpieczne. Usunięcie samej kolumny z bazy to jeszcze osobna migracja.

Podwójny zapis musi być atomowy, a backfill idempotentny, bo przy dużych danych zostanie kiedyś przerwany i uruchomiony ponownie. Format tekstowy powinien mieć numer wersji, żeby odczyt nie musiał zgadywać, czym zapisano dane.

## Sytuacja

`BookingTable` ma starą kolumnę `csv` i nową, pustą kolumnę `payload` (migracja schematu już zrobiona). `start.BookingRepository` zna tylko format csv, np. `B1;anna@kino.pl;A5,A10;84.00`, bez wersji i bez nazw pól:

```java
public void save(Booking booking) {
    table.put(booking.id(), new BookingTable.Row(CsvBookingFormat.write(booking), null));
}
```

Zespół chce przejść na nowy, wersjonowany format. Zapisanie go "w miejscu", do tej samej kolumny, uniemożliwiłoby wycofanie wydania: stara wersja nie odczyta nowych danych.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s10 0 1` (0 = start).

1. **Expand + dual write (`step1`).** Powstaje `BookingPayloadFormat` z formatem `v2|id=B1|email=...|seats=A5 A10|total=84.00`. `save` zapisuje obie kolumny, `find` nadal czyta csv.
   **Dlaczego:** stara wersja aplikacji odczyta wszystko, co zapisze nowa (`step1DualWriteKeepsRollbackToTheOldVersionSafe`).
2. **Odczyt z fallbackiem (`step2`).** Zamianę wiersza na rezerwację wydzielamy do metody `read` (Extract Method): czyta `payload`, a gdy go brak, `csv`. Zapis zostaje podwójny.
   **Dlaczego:** wiersze zapisane przed krokiem 1 mają tylko starą kolumnę i nadal muszą być czytelne. Droga powrotu jest otwarta.
3. **Backfill (`step3`).** Metoda `migrateAll` dopisuje `payload` wierszom, które go nie mają, i zwraca liczbę zmigrowanych wierszy. Wiersze z `payload` pomija.
   **Dlaczego:** kolejność ma znaczenie: najpierw backfill, potem contract. Drugie uruchomienie zwraca 0, co jest dowodem gotowości do następnego kroku.
4. **Contract (`step4`).** `save` i `find` używają tylko `payload`. Znikają `read`, `migrateAll` i klasa starego formatu (Safe Delete).
   **Dlaczego:** migracja jest zamknięta dopiero wtedy, gdy stary format zniknął z kodu. Od tej chwili samo wycofanie kodu już nie wystarczy.

## Na co uważać

- Contract przed backfillem gubi stare wiersze. Test `step3BackfillIsIdempotentAndPreparesTheContract` pokazuje to wprost.
- Dual write bez atomowości: jeśli zapis jednej kolumny się uda, a drugiej nie, formaty się rozjadą. Tu oba trafiają do jednego wiersza naraz.
- Contract zamyka okno wycofania. Robi się go dopiero po okresie obserwacji ustalonym z góry.
- Żaden z formatów nie ucieka separatorów: średnik w csv albo `|` w nowym formacie zepsułby wiersz. Wersja w formacie pozwala to kiedyś naprawić kolejną migracją.
- Test `step4HasNoReferenceToTheOldFormat` szuka słowa "csv" (bez względu na wielkość liter) w każdym pliku `step4`, także w komentarzach.

## Testy

- `S10EquivalenceTest` - w start i każdym kroku zapisana rezerwacja wraca po odczycie bez zmian.
- `S10SolutionTest` - po kroku 1 stara wersja czyta dane nowej; w kroku 2 stary wiersz czyta się przez fallback; backfill jest idempotentny i dopiero po nim wersja po contract widzi stary wiersz; po kroku 4 stara wersja nie widzi nowych danych; format odrzuca nieznaną wersję; w `step4` nie ma żadnego odwołania do starego formatu.

## Efekt

Repozytorium pisze i czyta tylko wersjonowany `payload`, a w kodzie nie ma śladu starego formatu. Każdy krok był wdrażalny osobno i aż do backfillu odwracalny. Ceną jest zamknięte okno wycofania po contract i jeszcze jedna migracja schematu, która usunie starą kolumnę.
