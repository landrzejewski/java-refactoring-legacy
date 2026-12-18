package pl.training.workshop.m5.s08_composition.step1;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Krok 1 sceny s08: Replace Inheritance with Delegation (Fowler, wyd. 2: Replace Superclass with Delegate).
 *
 * Co się zmieniło: zbiór jest prywatnym polem {@code seats}, a {@code add}, {@code addAll},
 * {@code contains} i {@code size} delegują do niego. Wewnętrzne {@code add} z {@code LinkedHashSet.addAll}
 * trafia teraz do delegata, a nie do naszej metody, więc hurtowy wybór liczy każde miejsce raz.
 *
 * Zmiana zachowania (zamierzona): dwa miejsca dodane przez {@code addAll} to 2 kliknięcia, a nie 4.
 * Pozostała pułapka delegowania: wygenerowany przez IDE getter {@code getSeats()} wydaje delegata
 * na zewnątrz, więc da się go zmienić z pominięciem licznika. Usuniemy go w kroku 2.
 */
public class SeatSelection {
    private final Set<String> seats = new LinkedHashSet<>();
    private int clicks;

    public boolean add(String seat) {
        clicks++;
        return seats.add(seat);
    }

    public boolean addAll(Collection<? extends String> more) {
        clicks += more.size();
        // zmienione w kroku 1: addAll delegata woła add delegata, nie nasze
        return seats.addAll(more);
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

    // pułapka: getter wydaje delegata; getSeats().add(...) omija licznik
    public Set<String> getSeats() {
        return seats;
    }
}
