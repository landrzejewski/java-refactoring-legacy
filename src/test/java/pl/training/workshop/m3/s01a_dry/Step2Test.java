package pl.training.workshop.m3.s01a_dry;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s01a step2")
final class Step2Test extends CheckoutDocumentsContractTest {
    @Override
    protected CheckoutDocuments shop() {
        return new pl.training.workshop.m3.s01a_dry.step2.Shop();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s01a_dry.step2";
    }

    @Override
    protected int filesWithLoyaltyRule() {
        return 2;
    }
}
