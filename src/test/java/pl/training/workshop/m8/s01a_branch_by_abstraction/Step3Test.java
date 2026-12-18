package pl.training.workshop.m8.s01a_branch_by_abstraction;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s01a step3")
final class Step3Test extends ShippingEngineContractTest {
    @Override
    protected Checkout checkout(Properties config) {
        return new pl.training.workshop.m8.s01a_branch_by_abstraction.step3.CheckoutService(config);
    }

    @Override
    protected Engine engineFor(String setting) {
        return "LEGACY".equals(setting) ? Engine.LEGACY : Engine.RULES;
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s01a_branch_by_abstraction.step3";
    }

    @Override
    protected boolean hasAbstraction() {
        return true;
    }
}
