package pl.training.workshop.m9.s06_modularmonolith.step1;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

import pl.training.workshop.m9.s06_modularmonolith.step1.loyalty.Loyalty;
import pl.training.workshop.m9.s06_modularmonolith.step1.notifications.NotificationService;
import pl.training.workshop.m9.s06_modularmonolith.step1.repertoire.Screenings;
import pl.training.workshop.m9.s06_modularmonolith.step1.reporting.ReportService;
import pl.training.workshop.m9.s06_modularmonolith.step1.sales.BookingRepository;
import pl.training.workshop.m9.s06_modularmonolith.step1.sales.BookingService;

/**
 * Krok 1 (Move Class, Move Method): klasy trafiają do modułów nazwanych od obszarów biznesu, a
 * {@code CinemaManager} zostaje samą fasadą o niezmienionym publicznym API. Metody {@code book}, {@code pay},
 * {@code cancel}, {@code expireOld} i {@code use} przeszły do {@code sales.BookingService}, a {@code addScreening}
 * i {@code freeSeats} do {@code repertoire.Screenings}. Ciała metod przeniesiono bez zmian.
 *
 * <p>Co zostaje: moduły nadal spotykają się w globalnej bazie {@code LegacyDb}, która leży poza modułami.
 * S06ArchitectureTest pokazuje stan bez upiększeń: sprzedaż zna wszystkie trzy mapy i jest w cyklu z powiadomieniami.
 */
public class CinemaManager {
    /** Hak dla testów dodany "na chwilę" w 2019 roku. */
    static Supplier<LocalDateTime> clock = LocalDateTime::now;

    private final Screenings screenings = new Screenings();
    private final Loyalty loyalty = new Loyalty();
    private final BookingRepository repository = new BookingRepository();
    private final BookingService bookings =
            new BookingService(repository, new NotificationService(), () -> clock.get());
    private final ReportService reports = new ReportService(repository);

    public void addScreening(String id, String title, int format,
            LocalDateTime start, int rows, int seatsPerRow, int vipFromRow) {
        screenings.add(id, title, format, start, rows, seatsPerRow, vipFromRow);
    }

    public String book(String screeningId, String email, String phone,
            String[] seats, String[] types, boolean web, boolean ownGlasses) {
        return bookings.book(screeningId, email, phone, seats, types, web, ownGlasses);
    }

    public String pay(String bookingId, String card) {
        return bookings.pay(bookingId, card);
    }

    public String cancel(String bookingId) {
        return bookings.cancel(bookingId);
    }

    public void expireOld() {
        bookings.expireOld();
    }

    public String use(String bookingId) {
        return bookings.use(bookingId);
    }

    public int loyaltyPoints(String email) {
        return loyalty.points(email);
    }

    public String dailyReport(LocalDate day) {
        return reports.dailyReport(day);
    }

    public String settlement(String title, int week) {
        return reports.settlement(title, week);
    }

    public List<String> freeSeats(String screeningId) {
        return screenings.freeSeats(screeningId);
    }
}
