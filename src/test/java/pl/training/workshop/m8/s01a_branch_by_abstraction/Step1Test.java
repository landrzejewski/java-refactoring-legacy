package pl.training.workshop.m8.s01a_branch_by_abstraction;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s01a step1")
final class Step1Test extends ShippingEngineContractTest {
    @Override
    protected Checkout checkout(Properties config) {
        return new pl.training.workshop.m8.s01a_branch_by_abstraction.step1.CheckoutService(config);
    }

    @Override
    protected Engine engineFor(String setting) {
        return Engine.LEGACY;
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s01a_branch_by_abstraction.step1";
    }

    @Override
    protected boolean hasAbstraction() {
        return true;
    }
}
