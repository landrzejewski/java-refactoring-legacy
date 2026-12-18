package pl.training.workshop.m5.s08_composition.step2;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Krok 2 sceny s08 (rozwiązanie): Encapsulate Collection i wąska, finalna fasada.
 *
 * Co się zmieniło: zamiast delegata klient dostaje {@code seats()}, czyli niemodyfikowalną kopię listy
 * w kolejności wyboru. Klasa jest {@code final}, a {@code addAll} to pętla po własnym {@code add}, więc
 * kliknięcia liczy jedno miejsce w kodzie. Wołanie własnej metody na {@code this} jest tu bezpieczne,
 * bo klasa jest finalna i obie metody należą do nas.
 *
 * Kompromis (świadomy): to nie jest zgodny zamiennik {@code Set}. Klienci tracą przypisywalność do
 * {@code Set}, operacje {@code remove}, {@code clear}, {@code retainAll} oraz {@code equals} i
 * {@code hashCode} zbioru. Tę listę trzeba uzgodnić z klientami.
 */
public final class SeatSelection {
    private final Set<String> seats = new LinkedHashSet<>();
    private int clicks;

    public boolean add(String seat) {
        clicks++;
        return seats.add(seat);
    }

    public boolean addAll(Collection<? extends String> more) {
        boolean changed = false;
        for (String seat : more) {
            // zmienione w kroku 2: jedna ścieżka liczenia kliknięć
            changed |= add(seat);
        }
        return changed;
    }

    public boolean contains(String seat) {
        return seats.contains(seat);
    }

    public int size() {
        return seats.size();
    }

    public int clicks() {
        return clicks;
    }

    public List<String> seats() {
        // zmienione w kroku 2: kopia zamiast delegata, klient nie zmieni stanu
        return List.copyOf(seats);
    }
}
