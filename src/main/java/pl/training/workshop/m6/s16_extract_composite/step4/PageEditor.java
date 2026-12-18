package pl.training.workshop.m6.s16_extract_composite.step4;

/** Operacje redakcyjne na stronie produktu. */
public class PageEditor {
    static final String DISCLAIMER = "Zdjęcia mają charakter poglądowy.";

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PageEditor() {
    }

    /**
     * Dopisuje zastrzeżenie na końcu sekcji. Od kroku 1 przez {@code add}, a nie przez listę z gettera -
     * dzięki temu getter będzie mógł w kroku 4 zwracać kopię.
     */
    public void appendDisclaimer(PageSection section) {
        section.add(new Paragraph(DISCLAIMER));
    }
}
