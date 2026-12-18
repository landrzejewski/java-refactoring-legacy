package pl.training.workshop.m4.s11_encapsulatecollection.step3;

import pl.training.workshop.m4.s11_encapsulatecollection.Seat;

/**
 * Klient od kroku 1: woła operacje właściciela (addSeat, removeSeat) i nie dotyka już listy.
 * Dlatego kolejne kroki mogą zmienić to, co zwraca getter, bez zmian w tej klasie.
 */
public final class SeatDesk {
    public void select(Booking booking, Seat seat) {
        booking.addSeat(seat);
    }

    public void release(Booking booking, Seat seat) {
        booking.removeSeat(seat);
    }
}
