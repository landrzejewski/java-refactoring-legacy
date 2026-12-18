package pl.training.workshop.m3.s09_lsp.step1;

/**
 * Krok 1: Extract Interface. Rola "plan miejsc do odczytu", wydzielona z {@link Hall}. Celowo bez
 * {@code reserve}: tę obietnicę składa tylko sala, która naprawdę przyjmuje rezerwacje.
 * <p>Kontrakt odczytu: {@code freeSeats()} równa się liczbie miejsc 1..capacity, dla których
 * {@code isFree} zwraca {@code true}.
 */
public interface SeatMap {
    boolean isFree(int seat);

    int freeSeats();

    int capacity();
}
