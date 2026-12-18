package pl.training.workshop.m6.s15b_visitor_sealed;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s15b step3")
final class Step3Test extends CheckoutContractTest {
    @Override
    protected Checkout newCheckout() {
        return new pl.training.workshop.m6.s15b_visitor_sealed.step3.ReceiptService();
    }

    @Override
    protected boolean dispatchesWithoutInstanceof() {
        return true;
    }
}
