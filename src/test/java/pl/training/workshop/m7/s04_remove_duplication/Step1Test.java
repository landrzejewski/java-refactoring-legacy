package pl.training.workshop.m7.s04_remove_duplication;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s04 step1")
final class Step1Test extends VolumeDiscountContractTest {
    @Override
    protected Checkout web() {
        return new pl.training.workshop.m7.s04_remove_duplication.step1.WebCheckout();
    }

    @Override
    protected Checkout mobile() {
        return new pl.training.workshop.m7.s04_remove_duplication.step1.MobileCheckout();
    }

    @Override
    protected Checkout b2b() {
        return new pl.training.workshop.m7.s04_remove_duplication.step1.B2BQuote();
    }
}
