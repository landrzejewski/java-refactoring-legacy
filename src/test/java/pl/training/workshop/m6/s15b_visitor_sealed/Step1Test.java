package pl.training.workshop.m6.s15b_visitor_sealed;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s15b step1")
final class Step1Test extends CheckoutContractTest {
    @Override
    protected Checkout newCheckout() {
        return new pl.training.workshop.m6.s15b_visitor_sealed.step1.ReceiptService();
    }
}
