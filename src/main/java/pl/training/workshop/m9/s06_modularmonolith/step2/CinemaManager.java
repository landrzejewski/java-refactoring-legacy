package pl.training.workshop.m9.s06_modularmonolith.step2;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

import pl.training.workshop.m9.s06_modularmonolith.step2.loyalty.Loyalty;
import pl.training.workshop.m9.s06_modularmonolith.step2.notifications.NotificationService;
import pl.training.workshop.m9.s06_modularmonolith.step2.repertoire.Screenings;
import pl.training.workshop.m9.s06_modularmonolith.step2.reporting.ReportService;
import pl.training.workshop.m9.s06_modularmonolith.step2.sales.BookingService;

/**
 * Krok 2: globalna baza {@code LegacyDb} znika (Safe Delete). Seanse, rezerwacje i punkty mają po jednym
 * właścicielu: {@code Screenings}, {@code BookingRepository} w sprzedaży i {@code Loyalty}. Pozostałe moduły proszą
 * właściciela o operację albo czytają dane, które opublikował.
 *
 * <p>Efekt uboczny: nie ma globalnego stanu, więc każdy test dostaje świeży system bez czyszczenia map.
 * Co zostaje: cykl sprzedaż - powiadomienia (krok 3) i publiczne wnętrza modułów (krok 4).
 */
public class CinemaManager {
    /** Hak dla testów dodany "na chwilę" w 2019 roku. */
    static Supplier<LocalDateTime> clock = LocalDateTime::now;

    private final Screenings screenings = new Screenings();
    private final Loyalty loyalty = new Loyalty();
    private final BookingService bookings =
            new BookingService(screenings, loyalty, new NotificationService(), () -> clock.get());
    private final ReportService reports = new ReportService(bookings, screenings);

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
