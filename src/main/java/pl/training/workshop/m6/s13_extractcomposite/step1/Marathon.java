package pl.training.workshop.m6.s13_extractcomposite.step1;

import java.util.List;

/**
 * Krok 1: maraton jako podklasa {@link CompositeProgramItem}. Pole {@code children}, {@code add}
 * i {@code children()} zniknęły stąd, bo są w nadklasie.
 *
 * <p>Pola listy nie widać już bezpośrednio (jest prywatne w nadklasie), więc {@code minutes()}
 * i {@code describe()} korzystają z {@code children()}. Wynik bez zmian.
 */
public final class Marathon extends CompositeProgramItem {
    private final String name;

    public Marathon(String name) {
        this.name = name;
    }

    @Override
    public int minutes() {
        List<ProgramItem> children = children(); // zmienione w tym kroku: kopia z nadklasy zamiast pola
        int total = 0;
        for (ProgramItem child : children) {
            total += child.minutes();
        }
        return children.isEmpty() ? 0 : total + 15 * (children.size() - 1);
    }

    @Override
    public String describe() {
        return "Maraton " + name + " (" + minutes() + " min) "
                + children().stream().map(ProgramItem::describe).toList();
    }
}
