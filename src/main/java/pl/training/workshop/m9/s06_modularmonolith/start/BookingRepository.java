package pl.training.workshop.m9.s06_modularmonolith.start;

import java.util.Collection;

/**
 * Dostęp do tabeli rezerwacji we wspólnej bazie {@code LegacyDb}. Pod spodem globalna mapa i globalny licznik
 * numerów, wspólne dla wszystkich egzemplarzy {@code CinemaManager}.
 */
final class BookingRepository {
    String nextId() {
        return "B" + (LegacyDb.sequence++);
    }

    void save(Booking booking) {
        LegacyDb.BOOKINGS.put(booking.id(), booking);
    }

    /** Zwraca null, gdy rezerwacji nie ma - jak LegacyDb.BOOKINGS.get(); Optional to osobna zmiana. */
    Booking find(String id) {
        return LegacyDb.BOOKINGS.get(id);
    }

    Collection<Booking> all() {
        return LegacyDb.BOOKINGS.values();
    }
}
