package pl.training.workshop.m6.s01_strategy;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s01 step2")
final class Step2Test extends CheckoutContractTest {
    @Override
    protected Checkout newCheckout() {
        return new pl.training.workshop.m6.s01_strategy.step2.CheckoutService();
    }
}
