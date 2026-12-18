package pl.training.workshop.m3.s09_lsp.step2;

import java.util.Set;

/**
 * Krok 2 (rozwiązanie): Replace Inheritance with Delegation. Sala archiwalna implementuje tylko
 * rolę, której kontrakt spełnia, czyli {@link SeatMap}, i deleguje do prywatnej {@link Hall}
 * ({@code snapshot}). Metody {@code reserve} po prostu nie ma, więc kompilator nie pozwoli
 * przekazać sali archiwalnej do kasy.
 * <p>Kompromis: konstruktor wpisuje zajęte miejsca przez {@code Hall.reserve}, więc miejsce spoza sali
 * rzuca wyjątek już przy tworzeniu obiektu. W start takie dane przechodziły i po cichu psuły
 * {@code freeSeats()}. Dla poprawnych danych zachowanie jest takie samo.
 */
public final class ReadOnlyHall implements SeatMap {
    private final Hall snapshot;

    public ReadOnlyHall(int capacity, Set<Integer> taken) {
        this.snapshot = new Hall(capacity);
        taken.forEach(snapshot::reserve); // waliduje dane archiwalne kontraktem Hall
    }

    @Override
    public boolean isFree(int seat) {
        return snapshot.isFree(seat);
    }

    @Override
    public int freeSeats() {
        return snapshot.freeSeats();
    }

    @Override
    public int capacity() {
        return snapshot.capacity();
    }
}
