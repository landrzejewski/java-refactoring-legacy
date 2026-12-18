package pl.training.workshop.m7.s01_breakdependencies.step2;

import java.util.List;

import pl.training.workshop.m7.s01_breakdependencies.PaidBooking;

/**
 * Produkcyjna baza danych kina. Konstruktor otwiera połączenie z serwerem Oracle,
 * więc poza serwerownią rzuca IllegalStateException.
 *
 * Od kroku 1 implementuje BookingStore (Extract Interface). Kod metod się nie zmienił,
 * doszły tylko adnotacje @Override. Dzięki temu test może podać zamiast niej własny fake.
 */
public final class LegacyDatabase implements BookingStore {
    public LegacyDatabase() {
        throw new IllegalStateException("brak polaczenia z jdbc:oracle:thin:@prod-db:1521/CINEMA");
    }

    @Override
    public List<PaidBooking> paidBookings() {
        return List.of();
    }

    @Override
    public void markReminded(String bookingId) {
        // UPDATE bookings SET reminded = 1 WHERE id = ?
    }
}
