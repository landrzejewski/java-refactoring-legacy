package pl.training.workshop.m6.s17_pattern_cost;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s17 start")
final class StartTest extends LoyaltyContractTest {
    @Override
    protected Loyalty newLoyalty() {
        return new pl.training.workshop.m6.s17_pattern_cost.start.LoyaltyService();
    }
}
