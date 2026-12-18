package pl.training.workshop.m8.s03_preparatory;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s03 step1")
final class Step1Test extends PreparatoryContractTest {
    @Override
    protected Pricing pricing(Clock clock) {
        return pl.training.workshop.m8.s03_preparatory.step1.CheckoutPricing.create(clock);
    }
}
