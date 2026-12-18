package pl.training.exercises.m2.ex02_loyalty_weekend;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex02 start")
final class StartTest extends LoyaltyContractTest {
    @Override
    protected Loyalty newLoyalty() {
        return new pl.training.exercises.m2.ex02_loyalty_weekend.start.LoyaltyPoints();
    }
}
