package pl.training.workshop.m3.s09_lsp.step2;

/**
 * Rola "plan miejsc do odczytu", którą implementują {@link Hall} i {@link ReadOnlyHall}.
 * <p>Kontrakt odczytu: {@code freeSeats()} równa się liczbie miejsc 1..capacity, dla których
 * {@code isFree} zwraca {@code true}.
 */
public interface SeatMap {
    boolean isFree(int seat);

    int freeSeats();

    int capacity();
}
