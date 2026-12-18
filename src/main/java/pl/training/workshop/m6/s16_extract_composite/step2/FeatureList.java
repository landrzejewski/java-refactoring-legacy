package pl.training.workshop.m6.s16_extract_composite.step2;

import static java.util.stream.Collectors.joining;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s16_extract_composite.Block;

/**
 * Lista cech produktu („- wodoodporny”). Własna kopia zarządzania elementami podrzędnymi.
 *
 * <p>Inaczej niż sekcja: pole nazywa się {@code items}, getter zwraca KOPIĘ, a {@code add} po cichu
 * pomija {@code null} (import z systemu PIM czasem przysyła puste cechy).
 */
public class FeatureList extends CompositeBlock {
    private final List<Block> items = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public FeatureList() {
    }

    public void add(Block item) {
        if (item == null) {
            return;
        }
        items.add(item);
    }

    public List<Block> items() {
        return List.copyOf(items);
    }

    @Override
    public String text() {
        return items.stream().map(item -> "- " + item.text()).collect(joining("\n"));
    }
}
