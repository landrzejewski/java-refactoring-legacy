package pl.training.exercises.m3.ex03_loyalty_account.start;

/** Konto punktów z parą get/set - reguła „saldo nie jest ujemne” żyje u klientów. */
class LoyaltyAccount {
    private final String customerId;
    private int points;

    LoyaltyAccount(String customerId, int points) {
        this.customerId = customerId;
        this.points = points;
    }

    String getCustomerId() {
        return customerId;
    }

    int getPoints() {
        return points;
    }

    void setPoints(int points) {
        this.points = points;
    }
}
