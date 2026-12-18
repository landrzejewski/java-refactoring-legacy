package pl.training.workshop.m5.s03_extract_superclass.step1;

/**
 * Krok 1: pusta klasa bazowa. Nazwa to pojęcie z dziedziny - faktura i nota korygująca są dokumentami
 * sprzedaży - a nie {@code BaseDocument} czy {@code AbstractCommon} (slajd 5.3).
 *
 * <p>Abstrakcyjna, bo nie powstają jej bezpośrednie obiekty. Klasy dołączamy przez {@code extends} po jednej,
 * z testami po każdej.
 */
public abstract class Document {
}
