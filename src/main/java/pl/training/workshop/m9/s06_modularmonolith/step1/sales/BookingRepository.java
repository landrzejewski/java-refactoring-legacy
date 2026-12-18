package pl.training.workshop.m9.s06_modularmonolith.step1.sales;

import java.util.Collection;

import pl.training.workshop.m9.s06_modularmonolith.step1.LegacyDb;

/** Krok 1: przeniesione do modułu sprzedaży. Pod spodem nadal mapa w {@code LegacyDb}. */
public final class BookingRepository {
    public String nextId() {
        return "B" + (LegacyDb.sequence++);
    }

    public void save(Booking booking) {
        LegacyDb.BOOKINGS.put(booking.id(), booking);
    }

    /** Zwraca null, gdy rezerwacji nie ma - jak LegacyDb.BOOKINGS.get(); Optional to osobna zmiana. */
    public Booking find(String id) {
        return LegacyDb.BOOKINGS.get(id);
    }

    public Collection<Booking> all() {
        return LegacyDb.BOOKINGS.values();
    }
}
