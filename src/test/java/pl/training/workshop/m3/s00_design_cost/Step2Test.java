package pl.training.workshop.m3.s00_design_cost;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s00 step2")
final class Step2Test extends SalesDocumentsContractTest {
    @Override
    protected SalesDocuments documents() {
        return new pl.training.workshop.m3.s00_design_cost.step2.Shop();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s00_design_cost.step2";
    }

    @Override
    protected int filesKnowingBookRate() {
        return 1;
    }

    @Override
    protected int typesToUnderstand() {
        return 11;
    }
}
