package pl.training.workshop.m3.s01a_dry;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s01a start")
final class StartTest extends CheckoutDocumentsContractTest {
    @Override
    protected CheckoutDocuments shop() {
        return new pl.training.workshop.m3.s01a_dry.start.Shop();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s01a_dry.start";
    }

    @Override
    protected int filesWithLoyaltyRule() {
        return 3;
    }
}
