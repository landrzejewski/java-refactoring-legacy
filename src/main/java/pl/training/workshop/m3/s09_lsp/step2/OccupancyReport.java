package pl.training.workshop.m3.s09_lsp.step2;

/**
 * Raport zależy od roli {@link SeatMap} ("Use interface where possible"), nie od {@link Hall}.
 * Dzięki temu przyjmuje zarówno zwykłą salę, jak i salę archiwalną.
 */
public final class OccupancyReport {
    public String describe(SeatMap seats) {
        return "zajete " + (seats.capacity() - seats.freeSeats()) + " z " + seats.capacity();
    }
}
