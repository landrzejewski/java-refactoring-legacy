package pl.training.workshop.m3.s01c_yagni;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s01c step1")
final class Step1Test extends PaymentsContractTest {
    @Override
    protected Payments checkout(CardGateway gateway) {
        return new pl.training.workshop.m3.s01c_yagni.step1.Checkout(gateway);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s01c_yagni.step1";
    }

    @Override
    protected boolean usesReflection() {
        return true;
    }
}
