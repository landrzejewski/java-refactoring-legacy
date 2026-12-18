package pl.training.workshop.m8.s10_expandcontract.start;

import java.util.Optional;

import pl.training.workshop.m8.s10_expandcontract.Booking;
import pl.training.workshop.m8.s10_expandcontract.BookingTable;

/**
 * Start: repozytorium zna tylko kolumnę csv i stary format {@link CsvBookingFormat}.
 * <p>
 * Zespół chce przejść na nowy, wersjonowany format w kolumnie {@code payload}. Najprostsza droga,
 * zmiana formatu "w miejscu" (nowy format do tej samej kolumny), uniemożliwiłaby wycofanie
 * wydania: po powrocie do tej wersji kodu repozytorium nie odczyta danych zapisanych przez nową.
 * Flaga ani wycofanie pliku .jar nie cofną danych, które już są w bazie.
 * <p>
 * W czasie wdrożenia stara i nowa wersja działają jednocześnie na tej samej tabeli.
 */
public final class BookingRepository {
    private final BookingTable table;

    public BookingRepository(BookingTable table) {
        this.table = table;
    }

    public void save(Booking booking) {
        table.put(booking.id(), new BookingTable.Row(CsvBookingFormat.write(booking), null));
    }

    public Optional<Booking> find(String id) {
        return table.get(id).map(BookingTable.Row::csv).map(CsvBookingFormat::read);
    }
}
