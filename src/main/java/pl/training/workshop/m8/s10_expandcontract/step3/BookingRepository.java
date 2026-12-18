package pl.training.workshop.m8.s10_expandcontract.step3;

import java.util.Optional;

import pl.training.workshop.m8.s10_expandcontract.Booking;
import pl.training.workshop.m8.s10_expandcontract.BookingTable;

/**
 * Krok 3: backfill - {@link #migrateAll()} uzupełnia payload w starych wierszach.
 * <p>
 * Co się zmieniło: nowa metoda przegląda tabelę, wierszom bez payload dopisuje nowy format
 * odczytany ze starego i zachowuje kolumnę csv. Co bez zmian: zapis i odczyt.
 * <p>
 * Backfill jest idempotentny (wiersze z payload pomija), więc można go przerwać i uruchomić
 * ponownie. Zwracana liczba to dowód do logu wdrożenia: contract (krok 4) wolno zrobić dopiero,
 * gdy kolejne uruchomienie zwraca 0.
 */
public final class BookingRepository {
    private final BookingTable table;

    public BookingRepository(BookingTable table) {
        this.table = table;
    }

    public void save(Booking booking) {
        table.put(booking.id(), new BookingTable.Row(CsvBookingFormat.write(booking),
                BookingPayloadFormat.write(booking)));
    }

    public Optional<Booking> find(String id) {
        return table.get(id).map(BookingRepository::read);
    }

    /** Uzupełnia payload tam, gdzie go brakuje; zwraca liczbę zmigrowanych wierszy. */
    public int migrateAll() {
        int migrated = 0;
        for (String id : table.ids()) {
            BookingTable.Row row = table.get(id).orElseThrow();
            if (row.payload() == null) { // tylko wiersze bez nowego formatu - stąd idempotencja
                table.put(id, new BookingTable.Row(row.csv(),
                        BookingPayloadFormat.write(CsvBookingFormat.read(row.csv()))));
                migrated++;
            }
        }
        return migrated;
    }

    private static Booking read(BookingTable.Row row) {
        return row.payload() != null
                ? BookingPayloadFormat.read(row.payload())
                : CsvBookingFormat.read(row.csv()); // wiersz sprzed kroku 1
    }
}
