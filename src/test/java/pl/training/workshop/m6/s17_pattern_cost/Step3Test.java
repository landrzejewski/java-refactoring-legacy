package pl.training.workshop.m6.s17_pattern_cost;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s17 step3")
final class Step3Test extends LoyaltyContractTest {
    @Override
    protected Loyalty newLoyalty() {
        return new pl.training.workshop.m6.s17_pattern_cost.step3.LoyaltyService();
    }

    @Override
    protected int stepsDone() {
        return 3;
    }
}
