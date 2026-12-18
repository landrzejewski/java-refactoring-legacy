package pl.training.workshop.m3.s02b_ocp;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02b start")
final class StartTest extends CheckoutContractTest {
    @Override
    protected Checkout checkout() {
        return new pl.training.workshop.m3.s02b_ocp.start.PaymentDesk();
    }
}
