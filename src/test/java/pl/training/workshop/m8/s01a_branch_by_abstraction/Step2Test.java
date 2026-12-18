package pl.training.workshop.m8.s01a_branch_by_abstraction;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s01a step2")
final class Step2Test extends ShippingEngineContractTest {
    @Override
    protected Checkout checkout(Properties config) {
        return new pl.training.workshop.m8.s01a_branch_by_abstraction.step2.CheckoutService(config);
    }

    @Override
    protected Engine engineFor(String setting) {
        return "RULES".equals(setting) ? Engine.RULES : Engine.LEGACY;
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s01a_branch_by_abstraction.step2";
    }

    @Override
    protected boolean hasAbstraction() {
        return true;
    }
}
