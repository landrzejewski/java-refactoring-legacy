package pl.training.exercises.m3.ex03_loyalty_account.solution;

import pl.training.exercises.m3.ex03_loyalty_account.NotEnoughPoints;

/** Konto punktów pilnuje niezmiennika samo: klienci mówią {@code redeem}, nie liczą salda za konto. */
class LoyaltyAccount {
    private final String customerId;
    private int points;

    LoyaltyAccount(String customerId, int points) {
        this.customerId = customerId;
        this.points = points;
    }

    String customerId() {
        return customerId;
    }

    int points() {
        return points;
    }

    void redeem(int requested) {
        if (requested > points) {
            throw new NotEnoughPoints(points, requested);
        }
        points -= requested;
    }
}
