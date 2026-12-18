package pl.training.workshop.m9.s10_microservice_readiness;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m9.s10_microservice_readiness.step1.ShopApp;

@DisplayName("m9/s10 step1")
final class Step1Test extends LoyaltyExtractionContractTest {
    @Override
    protected Shop newShop(Transport transport) {
        return new ShopApp(transport);
    }

    @Override
    protected String variantPackage() {
        return SCENE + ".step1";
    }

    @Override
    protected LoyaltyPort remoteClient(Transport transport) {
        return new pl.training.workshop.m9.s10_microservice_readiness.step1.loyaltyclient.RemoteLoyaltyClient(transport);
    }
}
