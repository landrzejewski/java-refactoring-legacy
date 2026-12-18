package pl.training.workshop.m9.s05_bounded_context;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s05 step5")
final class Step5Test extends BoundedContextContractTest {
    @Override
    protected ShopOperations newShop() {
        return new pl.training.workshop.m9.s05_bounded_context.step5.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s05_bounded_context.step5";
    }
}
