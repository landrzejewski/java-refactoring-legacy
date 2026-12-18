package pl.training.workshop.m7.s01_breakdependencies.start;

import java.util.List;

import pl.training.workshop.m7.s01_breakdependencies.PaidBooking;

/**
 * Produkcyjna baza danych kina. Konstruktor otwiera połączenie z serwerem Oracle,
 * więc poza serwerownią rzuca IllegalStateException.
 *
 * Rola w scenie: pierwsza z trzech ukrytych zależności ShowtimeReminderJob.
 * Kto pisze new LegacyDatabase(), ten nie uruchomi kodu w teście.
 */
public final class LegacyDatabase {
    public LegacyDatabase() {
        throw new IllegalStateException("brak polaczenia z jdbc:oracle:thin:@prod-db:1521/CINEMA");
    }

    public List<PaidBooking> paidBookings() {
        return List.of();
    }

    public void markReminded(String bookingId) {
        // UPDATE bookings SET reminded = 1 WHERE id = ?
    }
}
