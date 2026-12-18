package pl.training.workshop.m9.s06_table_ownership;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s06 step2")
final class Step2Test extends TableOwnershipContractTest {
    @Override
    protected ShopOperations newShop() {
        return new pl.training.workshop.m9.s06_table_ownership.step2.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s06_table_ownership.step2";
    }
}
