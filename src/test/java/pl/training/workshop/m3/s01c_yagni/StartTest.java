package pl.training.workshop.m3.s01c_yagni;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s01c start")
final class StartTest extends PaymentsContractTest {
    @Override
    protected Payments checkout(CardGateway gateway) {
        return new pl.training.workshop.m3.s01c_yagni.start.Checkout(gateway);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s01c_yagni.start";
    }

    @Override
    protected boolean usesReflection() {
        return true;
    }
}
