package pl.training.workshop.m8.s10_expandcontract.step2;

import java.util.Optional;

import pl.training.workshop.m8.s10_expandcontract.Booking;
import pl.training.workshop.m8.s10_expandcontract.BookingTable;

/**
 * Krok 2: przełączenie odczytu na nową kolumnę z powrotem do starej (Extract Method {@code read}).
 * <p>
 * Co się zmieniło: {@code find} czyta payload, a gdy go brak - csv. Fallback jest potrzebny dla
 * wierszy zapisanych przed krokiem 1, które mają tylko starą kolumnę. Co bez zmian: podwójny
 * zapis, więc wycofanie do kroku 1 albo startu wciąż jest możliwe.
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

    private static Booking read(BookingTable.Row row) {
        return row.payload() != null
                ? BookingPayloadFormat.read(row.payload())
                : CsvBookingFormat.read(row.csv()); // wiersz sprzed kroku 1
    }
}
