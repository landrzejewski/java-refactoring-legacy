package pl.training.workshop.m8.s03_preparatory;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s03 start")
final class StartTest extends PreparatoryContractTest {
    @Override
    protected Pricing pricing(Clock clock) {
        return pl.training.workshop.m8.s03_preparatory.start.CheckoutPricing.create(clock);
    }
}
