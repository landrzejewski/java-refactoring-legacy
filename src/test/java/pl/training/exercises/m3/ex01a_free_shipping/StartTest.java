package pl.training.exercises.m3.ex01a_free_shipping;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex01a start")
final class StartTest extends CheckoutMessagesContractTest {
    @Override
    protected CheckoutMessages checkout() {
        return new pl.training.exercises.m3.ex01a_free_shipping.start.Checkout();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex01a_free_shipping.start";
    }

    @Override
    protected int filesWithThreshold() {
        return 2;
    }
}
