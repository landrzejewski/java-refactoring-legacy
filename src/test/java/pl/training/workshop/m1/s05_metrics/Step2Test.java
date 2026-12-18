package pl.training.workshop.m1.s05_metrics;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s05 step2")
final class Step2Test extends LoyaltyPointsContractTest {
    @Override
    protected LoyaltyRule rule() {
        return new pl.training.workshop.m1.s05_metrics.step2.LoyaltyPoints();
    }
}
