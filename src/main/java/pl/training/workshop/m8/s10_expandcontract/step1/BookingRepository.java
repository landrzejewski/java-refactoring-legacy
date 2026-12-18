package pl.training.workshop.m8.s10_expandcontract.step1;

import java.util.Optional;

import pl.training.workshop.m8.s10_expandcontract.Booking;
import pl.training.workshop.m8.s10_expandcontract.BookingTable;

/**
 * Krok 1: expand + dual write - zapis do obu kolumn, odczyt nadal ze starej.
 * <p>
 * Co się zmieniło: {@code save} zapisuje w jednym wierszu oba formaty. Co bez zmian: {@code find}
 * czyta csv, więc zachowanie dla klienta jest identyczne.
 * <p>
 * Wycofanie do poprzedniej wersji jest bezpieczne: stara wersja czyta csv, który wciąż powstaje.
 * Oba zapisy trafiają do jednego wiersza naraz - w prawdziwej bazie muszą być w jednej transakcji,
 * inaczej formaty się rozjadą.
 */
public final class BookingRepository {
    private final BookingTable table;

    public BookingRepository(BookingTable table) {
        this.table = table;
    }

    public void save(Booking booking) {
        table.put(booking.id(), new BookingTable.Row(CsvBookingFormat.write(booking), // dual write
                BookingPayloadFormat.write(booking)));
    }

    public Optional<Booking> find(String id) {
        return table.get(id).map(BookingTable.Row::csv).map(CsvBookingFormat::read);
    }
}
