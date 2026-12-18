package pl.training.workshop.m4.s11_encapsulatecollection.start;

import pl.training.workshop.m4.s11_encapsulatecollection.Seat;

/**
 * Klient kolekcji w start: wybór i zwolnienie miejsca robi bezpośrednio na liście właściciela
 * (booking.seats.add, booking.seats.remove). Booking nie wie, że jego stan się zmienił.
 */
public final class SeatDesk {
    public void select(Booking booking, Seat seat) {
        booking.seats.add(seat);
    }

    public void release(Booking booking, Seat seat) {
        booking.seats.remove(seat);
    }
}
