package pl.training.workshop.m3.s02b_ocp;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02b step1")
final class Step1Test extends CheckoutContractTest {
    @Override
    protected Checkout checkout() {
        return new pl.training.workshop.m3.s02b_ocp.step1.PaymentDesk();
    }
}
