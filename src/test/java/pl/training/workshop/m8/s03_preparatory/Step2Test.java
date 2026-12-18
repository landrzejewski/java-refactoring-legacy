package pl.training.workshop.m8.s03_preparatory;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s03 step2")
final class Step2Test extends PreparatoryContractTest {
    @Override
    protected Pricing pricing(Clock clock) {
        return pl.training.workshop.m8.s03_preparatory.step2.CheckoutPricing.create(clock);
    }
}
