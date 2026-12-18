package pl.training.workshop.m3.s01b_kiss;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s01b start")
final class StartTest extends PaymentFeesContractTest {
    @Override
    protected PaymentFees fees() {
        return new pl.training.workshop.m3.s01b_kiss.start.ShopFees();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s01b_kiss.start";
    }

    @Override
    protected boolean hasFlagArgument() {
        return true;
    }
}
