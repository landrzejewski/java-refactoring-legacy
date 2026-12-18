package pl.training.workshop.m3.s02b_ocp;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02b step3")
final class Step3Test extends CheckoutContractTest {
    @Override
    protected Checkout checkout() {
        return new pl.training.workshop.m3.s02b_ocp.step3.PaymentDesk();
    }
}
