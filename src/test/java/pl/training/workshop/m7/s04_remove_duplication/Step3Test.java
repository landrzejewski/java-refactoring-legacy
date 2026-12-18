package pl.training.workshop.m7.s04_remove_duplication;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m7/s04 step3")
final class Step3Test extends VolumeDiscountContractTest {
    @Override
    protected Checkout web() {
        return new pl.training.workshop.m7.s04_remove_duplication.step3.WebCheckout();
    }

    @Override
    protected Checkout mobile() {
        return new pl.training.workshop.m7.s04_remove_duplication.step3.MobileCheckout();
    }

    @Override
    protected Checkout b2b() {
        return new pl.training.workshop.m7.s04_remove_duplication.step3.B2BQuote();
    }

    @Override
    protected boolean webComputesExactly() {
        return true;
    }

    @Test
    @DisplayName("VolumeDiscount nie ma parametru logicznego")
    void sharedRuleHasNoBooleanFlag() throws ClassNotFoundException {
        assertNoBooleanParameter("pl.training.workshop.m7.s04_remove_duplication.step3.VolumeDiscount");
    }
}
