package pl.training.workshop.m7.s04_remove_duplication;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m7/s04 step4")
final class Step4Test extends VolumeDiscountContractTest {
    @Override
    protected Checkout web() {
        return new pl.training.workshop.m7.s04_remove_duplication.step4.WebCheckout();
    }

    @Override
    protected Checkout mobile() {
        return new pl.training.workshop.m7.s04_remove_duplication.step4.MobileCheckout();
    }

    @Override
    protected Checkout b2b() {
        return new pl.training.workshop.m7.s04_remove_duplication.step4.B2BQuote();
    }

    @Override
    protected boolean webComputesExactly() {
        return true;
    }

    @Test
    @DisplayName("VolumeDiscount nie ma parametru logicznego")
    void sharedRuleHasNoBooleanFlag() throws ClassNotFoundException {
        assertNoBooleanParameter("pl.training.workshop.m7.s04_remove_duplication.step4.VolumeDiscount");
    }
}
