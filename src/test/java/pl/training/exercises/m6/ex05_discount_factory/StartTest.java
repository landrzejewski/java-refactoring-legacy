package pl.training.exercises.m6.ex05_discount_factory;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex05 start")
final class StartTest extends PricingContractTest {
    @Override
    protected Pricing newPricing() {
        return new pl.training.exercises.m6.ex05_discount_factory.start.PricingModule();
    }
}
