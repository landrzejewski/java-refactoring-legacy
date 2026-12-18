package pl.training.workshop.m7.s04_remove_duplication;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s04 step2")
final class Step2Test extends VolumeDiscountContractTest {
    @Override
    protected Checkout web() {
        return new pl.training.workshop.m7.s04_remove_duplication.step2.WebCheckout();
    }

    @Override
    protected Checkout mobile() {
        return new pl.training.workshop.m7.s04_remove_duplication.step2.MobileCheckout();
    }

    @Override
    protected Checkout b2b() {
        return new pl.training.workshop.m7.s04_remove_duplication.step2.B2BQuote();
    }

    @Override
    protected boolean webComputesExactly() {
        return true;
    }
}
