package pl.training.workshop.m3.s09_lsp.step1;

/**
 * Krok 1: raport zależy od roli {@link SeatMap}, a nie od {@link Hall} (opcja "Use interface where
 * possible" przy Extract Interface). Parametr nazywa się teraz {@code seats}. Treść metody bez
 * zmian.
 */
public final class OccupancyReport {
    public String describe(SeatMap seats) {
        return "zajete " + (seats.capacity() - seats.freeSeats()) + " z " + seats.capacity();
    }
}
