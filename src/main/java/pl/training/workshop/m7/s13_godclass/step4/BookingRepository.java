package pl.training.workshop.m7.s13_godclass.step4;

import java.util.Collection;

/**
 * Jedyny właściciel dostępu do rezerwacji (krok 3).
 *
 * Pod spodem nadal globalna mapa LegacyDb: kolejność wstawiania i współdzielenie stanu
 * między instancjami CinemaManager zostają takie jak w start. Zmiana magazynu
 * (np. na bazę albo pamięć instancji) to osobny krok, który dotknie już tylko tej klasy.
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
