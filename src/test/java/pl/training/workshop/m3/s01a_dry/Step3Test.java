package pl.training.workshop.m3.s01a_dry;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s01a step3")
final class Step3Test extends CheckoutDocumentsContractTest {
    @Override
    protected CheckoutDocuments shop() {
        return new pl.training.workshop.m3.s01a_dry.step3.Shop();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s01a_dry.step3";
    }

    @Override
    protected int filesWithLoyaltyRule() {
        return 1;
    }
}
