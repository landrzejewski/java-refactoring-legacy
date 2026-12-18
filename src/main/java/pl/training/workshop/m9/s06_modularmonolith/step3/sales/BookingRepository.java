package pl.training.workshop.m9.s06_modularmonolith.step3.sales;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Krok 3: bez zmian względem poprzedniego kroku. */
final class BookingRepository {
    private final Map<String, Booking> bookings = new LinkedHashMap<>();
    private int sequence = 1;

    String nextId() {
        return "B" + sequence++;
    }

    void save(Booking booking) {
        bookings.put(booking.id(), booking);
    }

    /** Rezerwacja albo null, gdy jej nie ma. */
    Booking find(String id) {
        return bookings.get(id);
    }

    Collection<Booking> all() {
        return bookings.values();
    }
}
