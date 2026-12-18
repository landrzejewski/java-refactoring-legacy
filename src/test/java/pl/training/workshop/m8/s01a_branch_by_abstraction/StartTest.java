package pl.training.workshop.m8.s01a_branch_by_abstraction;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s01a start")
final class StartTest extends ShippingEngineContractTest {
    @Override
    protected Checkout checkout(Properties config) {
        return new pl.training.workshop.m8.s01a_branch_by_abstraction.start.CheckoutService(config);
    }

    @Override
    protected Engine engineFor(String setting) {
        return Engine.LEGACY;
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m8.s01a_branch_by_abstraction.start";
    }

    @Override
    protected boolean hasAbstraction() {
        return false;
    }
}
