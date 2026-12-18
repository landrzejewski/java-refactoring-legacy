package pl.training.workshop.m4.s10_named_constants;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/s10 step3")
final class Step3Test extends CartPricingContractTest {
    @Override
    protected CartPricing newCartService() {
        return new pl.training.workshop.m4.s10_named_constants.step3.CartService();
    }
}
