package pl.training.workshop.m9.s02_tableownership;

/** Stabilny kontrakt sceny: operacje widoczne dla kasjera i księgowości. */
public interface CinemaApi {
    String book(String email, int amount);

    String pay(String bookingId);

    /** Zamienia 10 punktów na darmową rezerwację. */
    String payWithPoints(String bookingId);

    int points(String email);

    String revenueReport();
}
