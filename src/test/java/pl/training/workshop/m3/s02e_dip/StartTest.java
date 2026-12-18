package pl.training.workshop.m3.s02e_dip;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02e start")
final class StartTest extends OrdersContractTest {
    @Override
    protected Orders shop(HttpTransport http) {
        return pl.training.workshop.m3.s02e_dip.start.Shop.create(http);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s02e_dip.start";
    }

    @Override
    protected boolean rulesDependOnTechnicalDetail() {
        return true;
    }
}
