package pl.training.exercises.m4.ex07_loyalty_points.start;

/** Konto punktów lojalnościowych. Tu pracujesz. Nie zmieniaj konstruktora - używają go testy. */
public class LoyaltyAccount {
    public final String customerId;
    public int points;

    public LoyaltyAccount(String customerId, int points) {
        this.customerId = customerId;
        this.points = points;
    }
}
