package pl.training.workshop.m9.s01_packagebymodule.step1.loyalty;

/** Krok 1: przeniesione do modułu {@code loyalty} bez zmian. Wciąż tylko odczyt punktów. */
public final class LoyaltyService {
    private final LoyaltyRepository points;

    public LoyaltyService(LoyaltyRepository points) {
        this.points = points;
    }

    public int points(String email) {
        return points.find(email);
    }
}
