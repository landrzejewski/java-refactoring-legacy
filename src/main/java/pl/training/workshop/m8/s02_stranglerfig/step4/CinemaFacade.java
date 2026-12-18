package pl.training.workshop.m8.s02_stranglerfig.step4;

import java.util.Map;

import pl.training.workshop.m8.s02_stranglerfig.BookingLedger;
import pl.training.workshop.m8.s02_stranglerfig.CinemaApi;

/**
 * Krok 4: usunięcie legacy (Safe Delete). Po zamknięciu okna wycofania klasa {@code LegacyCinema}
 * znika z pakietu - kryterium usunięcia było znane od kroku 1: zero ruchu do starego systemu.
 * <p>
 * Kod fasady jest taki sam jak w kroku 3. Zostaje jako granica publicznego API; gdy routing
 * przestanie być potrzebny, można ją uprościć albo zastąpić jednym modułem.
 */
public final class CinemaFacade implements CinemaApi {
    private final BookingModule bookings;
    private final ReportModule reports;

    public CinemaFacade(BookingLedger ledger) {
        this.bookings = new BookingModule(ledger);
        this.reports = new ReportModule(ledger);
    }

    @Override
    public String book(String email, String title, int format, int tickets, boolean web) {
        return bookings.book(email, title, format, tickets, web);
    }

    @Override
    public String report() {
        return reports.report();
    }

    /** Żywa dokumentacja routingu: kto obsługuje którą operację. */
    public Map<String, String> routes() {
        return Map.of("book", "new", "report", "new");
    }
}
