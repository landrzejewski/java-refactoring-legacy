package pl.training.workshop.m9.s01_packagebymodule.step1.loyalty;

public final class LoyaltyService {
    private final LoyaltyRepository points;

    public LoyaltyService(LoyaltyRepository points) {
        this.points = points;
    }

    public int points(String email) {
        return points.find(email);
    }
}
