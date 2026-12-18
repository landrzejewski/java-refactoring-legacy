package pl.training.workshop.m6.s04_builder.step4;

import java.util.ArrayList;
import java.util.List;

/**
 * Budowniczy drzewa XML (slajd 6.4, „Hermetyzacja Kompozytu Budowniczym”). Pamięta bieżący węzeł:
 * {@link #addChild(String)} dodaje węzeł podrzędny, {@link #addSibling(String)} węzeł na tym samym poziomie,
 * a {@link #addToParent(String, String)} węzeł pod najbliższym przodkiem o podanej nazwie. Każda z nich czyni
 * nowy węzeł bieżącym, więc {@link #addAttribute(String, String)} dotyczy ostatnio dodanego węzła.
 *
 * <p>Reguły budowy sprawdzamy w każdym kroku: błąd pojawia się tam, gdzie klient go popełnił
 * (slajd „Moment sprawdzania danych i koszty Budowniczego”).
 *
 * <p>Krok 4: budowniczy jest jednorazowy. Po {@link #toXml()} kolejne operacje zgłaszają błąd, zamiast po cichu
 * zmieniać drzewo, z którego powstał już wynik.
 */
public class TagBuilder {
    private final TagNode root;
    // ścieżka od korzenia do bieżącego węzła
    private final List<TagNode> path = new ArrayList<>();
    private boolean finished;

    public TagBuilder(String rootName) {
        this.root = new TagNode(rootName);
        path.add(root);
    }

    public TagBuilder addChild(String name) {
        ensureNotFinished();
        TagNode child = new TagNode(name);
        current().add(child);
        path.add(child);
        return this;
    }

    public TagBuilder addSibling(String name) {
        ensureNotFinished();
        if (path.size() == 1) {
            throw new IllegalStateException("root element cannot have siblings");
        }
        path.removeLast();
        return addChild(name);
    }

    public TagBuilder addToParent(String parentName, String childName) {
        ensureNotFinished();
        for (int i = path.size() - 1; i >= 0; i--) {
            if (path.get(i).name().equals(parentName)) {
                path.subList(i + 1, path.size()).clear();
                return addChild(childName);
            }
        }
        throw new IllegalStateException("no element " + parentName + " above " + current().name());
    }

    public TagBuilder addAttribute(String name, String value) {
        ensureNotFinished();
        current().addAttribute(name, value);
        return this;
    }

    public String toXml() {
        finished = true;
        return root.toXml();
    }

    private TagNode current() {
        return path.getLast();
    }

    private void ensureNotFinished() {
        if (finished) {
            throw new IllegalStateException("builder already finished");
        }
    }
}
