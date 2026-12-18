package pl.training.workshop.m6.s04_builder.step2;

import java.util.ArrayList;
import java.util.List;

/**
 * Budowniczy drzewa XML (slajd 6.4, „Hermetyzacja Kompozytu Budowniczym”). Krok 2: pamięta bieżący węzeł.
 * {@link #addChild(String)} dodaje do niego węzeł podrzędny i czyni go bieżącym, a
 * {@link #addAttribute(String, String)} dotyczy ostatnio dodanego węzła.
 */
public class TagBuilder {
    private final TagNode root;
    // ścieżka od korzenia do bieżącego węzła
    private final List<TagNode> path = new ArrayList<>();

    public TagBuilder(String rootName) {
        this.root = new TagNode(rootName);
        path.add(root);
    }

    public TagBuilder addChild(String name) {
        TagNode child = new TagNode(name);
        current().add(child);
        path.add(child);
        return this;
    }

    public TagBuilder addAttribute(String name, String value) {
        current().addAttribute(name, value);
        return this;
    }

    public String toXml() {
        return root.toXml();
    }

    private TagNode current() {
        return path.getLast();
    }
}
