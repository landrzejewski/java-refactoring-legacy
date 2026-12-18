package pl.training.workshop.m3.s09_lsp.step1;

import java.util.Set;
import java.util.TreeSet;

/**
 * Krok 1: {@code Hall} implementuje {@link SeatMap}, metody odczytu mają {@code @Override}. Poza
 * tym bez zmian, łącznie z chronionym konstruktorem dla podklas.
 * <p>Kontrakt {@link #reserve}: dla wolnego miejsca z zakresu 1..capacity rezerwuje je. Potem
 * {@code isFree(seat) == false}, a {@code freeSeats()} maleje o 1. Miejsce spoza zakresu:
 * {@link IllegalArgumentException}. Zajęte miejsce: {@link IllegalStateException}. Kontrakt nie
 * przewiduje odmowy typu "ta sala w ogóle nie przyjmuje rezerwacji".
 */
public class Hall implements SeatMap {
    private final int capacity;
    private final Set<Integer> taken = new TreeSet<>();

    public Hall(int capacity) {
        this.capacity = capacity;
    }

    protected Hall(int capacity, Set<Integer> alreadyTaken) {
        this.capacity = capacity;
        this.taken.addAll(alreadyTaken);
    }

    public void reserve(int seat) {
        if (seat < 1 || seat > capacity) {
            throw new IllegalArgumentException("brak miejsca " + seat);
        }
        if (!taken.add(seat)) {
            throw new IllegalStateException("miejsce zajete: " + seat);
        }
    }

    @Override
    public boolean isFree(int seat) {
        return seat >= 1 && seat <= capacity && !taken.contains(seat);
    }

    @Override
    public int freeSeats() {
        return capacity - taken.size();
    }

    @Override
    public int capacity() {
        return capacity;
    }
}
