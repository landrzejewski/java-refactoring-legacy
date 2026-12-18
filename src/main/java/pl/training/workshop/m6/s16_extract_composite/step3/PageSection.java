package pl.training.workshop.m6.s16_extract_composite.step3;

import static java.util.stream.Collectors.joining;

import java.util.List;

import pl.training.workshop.m6.s16_extract_composite.Block;

/**
 * Sekcja strony produktu. Krok 3: pole i {@code add} są w {@link CompositeBlock}. Getter nadal zwraca
 * żywą listę - zachowanie sekcji się nie zmieniło.
 */
public class PageSection extends CompositeBlock {
    private final String title;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PageSection(String title) {
        this.title = title;
    }

    public List<Block> children() {
        return children;
    }

    @Override
    public String text() {
        return title + "\n" + children.stream().map(Block::text).collect(joining("\n"));
    }
}
