package pl.training.workshop.m6.s01_strategy;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s01 start")
final class StartTest extends CheckoutContractTest {
    @Override
    protected Checkout newCheckout() {
        return new pl.training.workshop.m6.s01_strategy.start.CheckoutService();
    }
}
