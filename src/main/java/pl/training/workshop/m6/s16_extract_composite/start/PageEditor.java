package pl.training.workshop.m6.s16_extract_composite.start;

/** Operacje redakcyjne na stronie produktu. */
public class PageEditor {
    static final String DISCLAIMER = "Zdjęcia mają charakter poglądowy.";

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PageEditor() {
    }

    /** Dopisuje zastrzeżenie na końcu sekcji. Start: przez żywą listę zwracaną przez getter. */
    public void appendDisclaimer(PageSection section) {
        section.children().add(new Paragraph(DISCLAIMER));
    }
}
