package pl.training.workshop.m6.s16_extract_composite.step4;

import static java.util.stream.Collectors.joining;

import pl.training.workshop.m6.s16_extract_composite.Block;

/**
 * Sekcja strony produktu. Krok 4: zarządzanie elementami podrzędnymi w całości dziedziczone z
 * {@link CompositeBlock}, a {@code children()} zwraca teraz kopię. Zostaje tylko tytuł i reguła tekstu.
 */
public class PageSection extends CompositeBlock {
    private final String title;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PageSection(String title) {
        this.title = title;
    }

    @Override
    public String text() {
        return title + "\n" + children().stream().map(Block::text).collect(joining("\n"));
    }
}
