package pl.training.workshop.m3.s01c_yagni;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s01c step2")
final class Step2Test extends PaymentsContractTest {
    @Override
    protected Payments checkout(CardGateway gateway) {
        return new pl.training.workshop.m3.s01c_yagni.step2.Checkout(gateway);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s01c_yagni.step2";
    }

    @Override
    protected boolean usesReflection() {
        return false;
    }
}
