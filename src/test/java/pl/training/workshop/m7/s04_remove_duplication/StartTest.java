package pl.training.workshop.m7.s04_remove_duplication;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s04 start")
final class StartTest extends VolumeDiscountContractTest {
    @Override
    protected Checkout web() {
        return new pl.training.workshop.m7.s04_remove_duplication.start.WebCheckout();
    }

    @Override
    protected Checkout mobile() {
        return new pl.training.workshop.m7.s04_remove_duplication.start.MobileCheckout();
    }

    @Override
    protected Checkout b2b() {
        return new pl.training.workshop.m7.s04_remove_duplication.start.B2BQuote();
    }
}
