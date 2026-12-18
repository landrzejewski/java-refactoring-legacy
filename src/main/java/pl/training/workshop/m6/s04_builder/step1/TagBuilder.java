package pl.training.workshop.m6.s04_builder.step1;

/**
 * Budowniczy drzewa XML (slajd 6.4, „Hermetyzacja Kompozytu Budowniczym”). Krok 1: tworzy węzeł główny
 * i zwraca wynik. Eksporter jeszcze go nie używa - każdą operację najpierw sprawdzamy testem, który porównuje
 * wynik ze starym sposobem budowy.
 */
public class TagBuilder {
    private final TagNode root;

    public TagBuilder(String rootName) {
        this.root = new TagNode(rootName);
    }

    public String toXml() {
        return root.toXml();
    }
}
