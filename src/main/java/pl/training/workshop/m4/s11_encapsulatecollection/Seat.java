package pl.training.workshop.m4.s11_encapsulatecollection;

/**
 * Stabilny kontrakt sceny: miejsce na sali (rząd i numer), wspólne dla wszystkich wariantów.
 *
 * <p>To niezmienny rekord, dlatego niemodyfikowalna lista miejsc wystarcza do ochrony stanu Booking.
 * Przy mutowalnych elementach sama lista tylko do odczytu by nie wystarczyła.
 */
public record Seat(int row, int number) {
    @Override
    public String toString() {
        return row + "/" + number;
    }
}
