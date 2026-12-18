package pl.training.workshop.m3.s02b_ocp;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02b step2")
final class Step2Test extends CheckoutContractTest {
    @Override
    protected Checkout checkout() {
        return new pl.training.workshop.m3.s02b_ocp.step2.PaymentDesk();
    }
}
