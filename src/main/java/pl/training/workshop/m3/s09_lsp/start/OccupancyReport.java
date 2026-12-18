package pl.training.workshop.m3.s09_lsp.start;

/**
 * Klient odczytu: raport obłożenia. Potrzebuje tylko planu miejsc ({@code capacity},
 * {@code freeSeats}), a mimo to przyjmuje całą {@link Hall}, razem z możliwością rezerwacji.
 */
public final class OccupancyReport {
    public String describe(Hall hall) {
        return "zajete " + (hall.capacity() - hall.freeSeats()) + " z " + hall.capacity();
    }
}
