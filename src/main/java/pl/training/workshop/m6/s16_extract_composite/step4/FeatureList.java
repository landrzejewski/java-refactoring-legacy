package pl.training.workshop.m6.s16_extract_composite.step4;

import static java.util.stream.Collectors.joining;

import java.util.List;

import pl.training.workshop.m6.s16_extract_composite.Block;

/**
 * Lista cech produktu. Krok 4: {@code items()} zostaje jako nazwa używana przez szablony stron i deleguje
 * do {@code children()}. Usunięcie starej nazwy to osobny krok po przełączeniu szablonów.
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
        return children();
    }

    @Override
    public String text() {
        return children().stream().map(item -> "- " + item.text()).collect(joining("\n"));
    }
}
