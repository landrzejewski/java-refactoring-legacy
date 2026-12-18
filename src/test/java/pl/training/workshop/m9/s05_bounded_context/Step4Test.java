package pl.training.workshop.m9.s05_bounded_context;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s05 step4")
final class Step4Test extends BoundedContextContractTest {
    @Override
    protected ShopOperations newShop() {
        return new pl.training.workshop.m9.s05_bounded_context.step4.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s05_bounded_context.step4";
    }
}
