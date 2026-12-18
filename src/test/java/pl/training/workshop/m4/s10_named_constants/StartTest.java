package pl.training.workshop.m4.s10_named_constants;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s10 start")
final class StartTest extends CartPricingContractTest {
    @Override
    protected CartPricing newCartService() {
        return new pl.training.workshop.m4.s10_named_constants.start.CartService();
    }
}
