package pl.training.workshop.m9.s10_microservice_readiness;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m9.s10_microservice_readiness.start.ShopApp;

@DisplayName("m9/s10 start")
final class StartTest extends LoyaltyExtractionContractTest {
    @Override
    protected Shop newShop(Transport transport) {
        return new ShopApp(transport);
    }

    @Override
    protected String variantPackage() {
        return SCENE + ".start";
    }
}
