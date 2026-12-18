package pl.training.workshop.m9.s02_tableownership;

/**
 * Stabilny kontrakt sceny: operacje widoczne dla kasjera (rezerwacja, płatność kartą lub punktami) i księgowości
 * (raport przychodu). Wszystkie warianty go implementują, a S02EquivalenceTest sprawdza, że wyniki są identyczne.
 */
public interface CinemaApi {
    String book(String email, int amount);

    String pay(String bookingId);

    /** Zamienia 10 punktów na darmową rezerwację. */
    String payWithPoints(String bookingId);

    int points(String email);

    String revenueReport();
}
