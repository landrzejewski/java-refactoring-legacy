package pl.training.workshop.m6.s16_extract_composite;

/**
 * Blok strony produktu w CMS sklepu - Komponent w nomenklaturze Kompozytu. Kontrakt sceny: nie zmieniaj.
 * Klasy bloków ({@code Paragraph}, {@code PageSection}, {@code FeatureList}) są w pakietach wariantów.
 */
public interface Block {
    /** Tekst bloku do podglądu i wersji tekstowej e-maila. */
    String text();
}
