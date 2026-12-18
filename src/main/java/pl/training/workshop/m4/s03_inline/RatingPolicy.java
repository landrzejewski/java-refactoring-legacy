package pl.training.workshop.m4.s03_inline;

/** Kontrakt sceny: ocena kuriera, 1 = dobra, 2 = do rozmowy z kierownikiem. Nie zmieniaj. */
public interface RatingPolicy {
    int rating(Courier courier);
}
