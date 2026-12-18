package pl.training.workshop.m6.s13_extractcomposite.start;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Start: kompozyt - maraton filmowy. Czas maratonu to suma czasów pozycji plus 15 minut
 * przerwy między każdymi dwiema kolejnymi pozycjami.
 *
 * <p>Co boli w utrzymaniu: obsługa dzieci (lista, {@code add} z kontrolą {@code null},
 * {@code children()} jako kopia, pętla sumująca, opis) jest skopiowana w {@link ShortsBlock}.
 * Nowa operacja na dzieciach, np. usuwanie pozycji, trzeba dopisać w obu klasach, a kopie
 * z czasem zaczną się różnić.
 *
 * <p>Uważaj: obie klasy wyglądają prawie tak samo, ale {@code minutes()} wyraża w nich różne
 * reguły. Porównuj znaczenie, a nie tekst.
 */
public final class Marathon implements ProgramItem {
    private final String name;
    private final List<ProgramItem> children = new ArrayList<>();

    public Marathon(String name) {
        this.name = name;
    }

    public void add(ProgramItem child) {
        children.add(Objects.requireNonNull(child, "child"));
    }

    public List<ProgramItem> children() {
        return List.copyOf(children);
    }

    @Override
    public int minutes() {
        int total = 0;
        for (ProgramItem child : children) {
            total += child.minutes();
        }
        // Reguła tylko maratonu: przerwy między pozycjami (pusty maraton trwa 0 minut).
        return children.isEmpty() ? 0 : total + 15 * (children.size() - 1);
    }

    @Override
    public String describe() {
        return "Maraton " + name + " (" + minutes() + " min) "
                + children.stream().map(ProgramItem::describe).toList();
    }
}
