package pl.training.workshop.m6.s16_extract_composite.step2;

import static java.util.stream.Collectors.joining;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import pl.training.workshop.m6.s16_extract_composite.Block;

/**
 * Sekcja strony produktu: tytuł i bloki podrzędne. Sama zarządza swoją listą (slajd 6.16).
 *
 * <p>Getter {@code children()} zwraca ŻYWĄ listę. Od kroku 1 nikt w sklepie nie dopisuje już przez nią
 * bloków, ale zachowanie gettera jeszcze się nie zmieniło. {@code add} odrzuca {@code null}.
 */
public class PageSection extends CompositeBlock {
    private final String title;
    private final List<Block> children = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PageSection(String title) {
        this.title = title;
    }

    public void add(Block child) {
        children.add(Objects.requireNonNull(child, "child"));
    }

    public List<Block> children() {
        return children;
    }

    @Override
    public String text() {
        return title + "\n" + children.stream().map(Block::text).collect(joining("\n"));
    }
}
