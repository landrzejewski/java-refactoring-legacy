package pl.training.workshop.m9.s10_microservice_readiness;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m9.s10_microservice_readiness.step2.ShopApp;

@DisplayName("m9/s10 step2")
final class Step2Test extends LoyaltyExtractionContractTest {
    @Override
    protected Shop newShop(Transport transport) {
        return new ShopApp(transport);
    }

    @Override
    protected String variantPackage() {
        return SCENE + ".step2";
    }

    @Override
    protected LoyaltyPort remoteClient(Transport transport) {
        return new pl.training.workshop.m9.s10_microservice_readiness.step2.loyaltyclient.RemoteLoyaltyClient(transport);
    }

    @Override
    protected boolean resilientClient() {
        return true;
    }
}
