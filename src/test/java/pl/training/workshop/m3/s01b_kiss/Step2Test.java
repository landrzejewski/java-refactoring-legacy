package pl.training.workshop.m3.s01b_kiss;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s01b step2")
final class Step2Test extends PaymentFeesContractTest {
    @Override
    protected PaymentFees fees() {
        return new pl.training.workshop.m3.s01b_kiss.step2.ShopFees();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s01b_kiss.step2";
    }

    @Override
    protected boolean hasFlagArgument() {
        return false;
    }
}
