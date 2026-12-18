package pl.training.workshop.m3.s00_design_cost;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s00 start")
final class StartTest extends SalesDocumentsContractTest {
    @Override
    protected SalesDocuments documents() {
        return new pl.training.workshop.m3.s00_design_cost.start.Shop();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s00_design_cost.start";
    }

    @Override
    protected int filesKnowingBookRate() {
        return 3;
    }

    @Override
    protected int typesToUnderstand() {
        return 4;
    }
}
