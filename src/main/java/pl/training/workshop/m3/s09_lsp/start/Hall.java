package pl.training.workshop.m3.s09_lsp.start;

import java.util.Set;
import java.util.TreeSet;

/**
 * Sala kinowa z miejscami 1..capacity. Klasa nie jest {@code final}, ma chroniony konstruktor dla
 * podklas.
 * <p>Kontrakt {@link #reserve}: dla wolnego miejsca z zakresu 1..capacity rezerwuje je. Potem
 * {@code isFree(seat) == false}, a {@code freeSeats()} maleje o 1. Miejsce spoza zakresu:
 * {@link IllegalArgumentException}. Zajęte miejsce: {@link IllegalStateException}. Kontrakt nie
 * przewiduje odmowy typu "ta sala w ogóle nie przyjmuje rezerwacji".
 * <p>Ten kontrakt jest obietnicą dla każdego, kto dostaje {@code Hall}, na przykład dla
 * {@link BoxOffice}. Każda podklasa musi go dotrzymać, bo kod klienta nie wie, którą klasę dostał.
 */
public class Hall {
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

    public boolean isFree(int seat) {
        return seat >= 1 && seat <= capacity && !taken.contains(seat);
    }

    public int freeSeats() {
        return capacity - taken.size();
    }

    public int capacity() {
        return capacity;
    }
}
