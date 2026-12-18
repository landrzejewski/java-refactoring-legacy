package pl.training.workshop.m6.s16_extract_composite.step3;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import pl.training.workshop.m6.s16_extract_composite.Block;

/**
 * Krok 3 (Pull Up Field, Pull Up Method): pole z elementami podrzędnymi pod jedną nazwą {@code children}
 * i metoda {@code add}. Reguła {@code null} w {@code add} to reguła sekcji - lista cech, która {@code null}
 * pomijała, nadpisuje {@code add} jawnie. Różnica jest teraz widoczna w jednym miejscu.
 *
 * <p>Pole jest jeszcze {@code protected}, bo sekcja zwraca je klientom jako żywą listę. Krok 4 to zmieni.
 */
public abstract class CompositeBlock implements Block {
    protected final List<Block> children = new ArrayList<>();

    public void add(Block child) {
        children.add(Objects.requireNonNull(child, "child"));
    }
}
