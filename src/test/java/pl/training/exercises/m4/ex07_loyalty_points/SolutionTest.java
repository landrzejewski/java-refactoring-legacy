package pl.training.exercises.m4.ex07_loyalty_points;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m4.ex07_loyalty_points.solution.LoyaltyAccount;
import pl.training.exercises.m4.ex07_loyalty_points.solution.OrderService;
import pl.training.exercises.m4.ex07_loyalty_points.solution.ReturnService;
import pl.training.exercises.m4.ex07_loyalty_points.solution.RewardService;

@DisplayName("m4/ex07 solution")
final class SolutionTest extends LoyaltyPointsContractTest<LoyaltyAccount> {
    @Override
    protected LoyaltyAccount newAccount(String customerId, int points) {
        return new LoyaltyAccount(customerId, points);
    }

    @Override
    protected int orderPaid(LoyaltyAccount account, BigDecimal total) {
        return new OrderService().orderPaid(account, total);
    }

    @Override
    protected int itemReturned(LoyaltyAccount account, BigDecimal refund) {
        return new ReturnService().itemReturned(account, refund);
    }

    @Override
    protected int redeemReward(LoyaltyAccount account, int cost) {
        return new RewardService().redeemReward(account, cost);
    }
}
