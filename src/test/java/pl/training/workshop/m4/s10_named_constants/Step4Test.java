package pl.training.workshop.m4.s10_named_constants;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s10 step4")
final class Step4Test extends CartPricingContractTest {
    @Override
    protected CartPricing newCartService() {
        return new pl.training.workshop.m4.s10_named_constants.step4.CartService();
    }
}
