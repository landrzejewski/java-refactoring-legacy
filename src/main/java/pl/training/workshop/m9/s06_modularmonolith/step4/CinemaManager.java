package pl.training.workshop.m9.s06_modularmonolith.step4;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

import pl.training.workshop.m9.s06_modularmonolith.step4.loyalty.Loyalty;
import pl.training.workshop.m9.s06_modularmonolith.step4.notifications.NotificationService;
import pl.training.workshop.m9.s06_modularmonolith.step4.repertoire.Screenings;
import pl.training.workshop.m9.s06_modularmonolith.step4.reporting.ReportService;
import pl.training.workshop.m9.s06_modularmonolith.step4.sales.BookingService;
import pl.training.workshop.m9.s06_modularmonolith.step4.sales.SalesEvent;

/**
 * Krok 4 (rozwiązanie): modularny monolit. Moduły wystawiają wąskie API, a ich wnętrza są prywatne dla pakietu.
 * Dozwolone zależności zapisuje S06ArchitectureTest, więc każda nowa wymaga świadomej decyzji. Ta klasa pozostaje
 * fasadą starego API i miejscem składania modułów.
 */
public class CinemaManager {
    /** Hak dla testów dodany "na chwilę" w 2019 roku. */
    static Supplier<LocalDateTime> clock = LocalDateTime::now;

    private final Screenings screenings = new Screenings();
    private final Loyalty loyalty = new Loyalty();
    private final NotificationService notifications = new NotificationService(loyalty);
    private final BookingService bookings = new BookingService(screenings, this::publish, () -> clock.get());
    private final ReportService reports = new ReportService(bookings, screenings);

    private void publish(SalesEvent event) {
        loyalty.on(event);
        notifications.on(event);
    }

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
