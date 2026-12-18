package pl.training.workshop.m6.s15b_visitor_sealed;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s15b step4")
final class Step4Test extends CheckoutContractTest {
    @Override
    protected Checkout newCheckout() {
        return new pl.training.workshop.m6.s15b_visitor_sealed.step4.ReceiptService();
    }

    @Override
    protected boolean dispatchesWithoutInstanceof() {
        return true;
    }

    @Override
    protected boolean sealedHierarchy() {
        return true;
    }
}
