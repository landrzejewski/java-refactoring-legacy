package pl.training.workshop.m8.s10_expandcontract.step4;

import java.util.Optional;

import pl.training.workshop.m8.s10_expandcontract.Booking;
import pl.training.workshop.m8.s10_expandcontract.BookingTable;

/**
 * Krok 4: contract - po backfillu i zamknięciu okna wycofania usuwamy stary format (Safe Delete
 * klasy formatu, fallbacku, backfillu i podwójnego zapisu).
 * <p>
 * Co się zmieniło: {@code save} zapisuje tylko payload, a {@code find} czyta tylko payload.
 * Co bez zmian: rezerwacja zapisana i odczytana wraca w tej samej postaci.
 * <p>
 * Cena: okno wycofania jest zamknięte - wersja sprzed migracji nie zobaczy nowych wierszy, więc
 * powrót wymagałby odtworzenia danych z kopii. Wiersz bez payload (gdyby backfill pominięto)
 * zniknąłby z odczytu. Usunięcie starej kolumny z tabeli to kolejna, osobna migracja schematu.
 */
public final class BookingRepository {
    private final BookingTable table;

    public BookingRepository(BookingTable table) {
        this.table = table;
    }

    public void save(Booking booking) {
        table.put(booking.id(), BookingTable.Row.withPayload(BookingPayloadFormat.write(booking)));
    }

    public Optional<Booking> find(String id) {
        return table.get(id).map(BookingTable.Row::payload).map(BookingPayloadFormat::read); // bez fallbacku
    }
}
