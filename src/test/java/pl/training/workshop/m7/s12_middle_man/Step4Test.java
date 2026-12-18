package pl.training.workshop.m7.s12_middle_man;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s12 step4")
final class Step4Test extends MiddleManContractTest {
    @Override
    protected ShopFront newShop(CustomerRepository repository) {
        return new pl.training.workshop.m7.s12_middle_man.step4.Shop(repository);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m7.s12_middle_man.step4";
    }

    @Override
    protected boolean directoryRemoved() {
        return true;
    }
}
