package pl.training.exercises.m4.ex07_loyalty_points.start;

/** Wymiana punktów na nagrodę. Nie zmieniaj sygnatury metody - używają jej testy. */
public class RewardService {

    /** Zwraca saldo punktów po wymianie. */
    public int redeemReward(LoyaltyAccount account, int cost) {
        if (account.points < cost) {
            throw new IllegalStateException("za mało punktów na koncie " + account.customerId);
        }
        account.points = account.points - cost;
        return account.points;
    }
}
