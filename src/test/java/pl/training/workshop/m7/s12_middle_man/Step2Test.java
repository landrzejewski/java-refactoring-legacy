package pl.training.workshop.m7.s12_middle_man;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s12 step2")
final class Step2Test extends MiddleManContractTest {
    @Override
    protected ShopFront newShop(CustomerRepository repository) {
        return new pl.training.workshop.m7.s12_middle_man.step2.Shop(repository);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m7.s12_middle_man.step2";
    }
}
