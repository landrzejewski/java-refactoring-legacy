package pl.training.exercises.m4.ex07_loyalty_points.solution;

/** Rozwiązanie: sprawdzenie salda przeszło do {@code LoyaltyAccount.spend} razem z odjęciem punktów. */
public class RewardService {

    public int redeemReward(LoyaltyAccount account, int cost) {
        return account.spend(cost);
    }
}
