package pl.training.workshop.m6.s16_extract_composite.step3;

import static java.util.stream.Collectors.joining;

import java.util.List;

import pl.training.workshop.m6.s16_extract_composite.Block;

/**
 * Lista cech produktu. Krok 3: pole {@code items} przeniesione do nadklasy pod nazwą {@code children}.
 * {@code add} nadpisane, bo lista cech pomija {@code null}, a sekcja go odrzuca - ta różnica jest
 * przypięta testem i czeka na decyzję właściciela reguły.
 */
public class FeatureList extends CompositeBlock {
    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public FeatureList() {
    }

    @Override
    public void add(Block item) {
        if (item == null) {
            return; // import z PIM czasem przysyła puste cechy - lista je pomija (inaczej niż sekcja)
        }
        super.add(item);
    }

    public List<Block> items() {
        return List.copyOf(children);
    }

    @Override
    public String text() {
        return children.stream().map(item -> "- " + item.text()).collect(joining("\n"));
    }
}
