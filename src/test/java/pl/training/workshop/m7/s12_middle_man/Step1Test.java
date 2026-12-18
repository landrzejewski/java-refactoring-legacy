package pl.training.workshop.m7.s12_middle_man;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s12 step1")
final class Step1Test extends MiddleManContractTest {
    @Override
    protected ShopFront newShop(CustomerRepository repository) {
        return new pl.training.workshop.m7.s12_middle_man.step1.Shop(repository);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m7.s12_middle_man.step1";
    }
}
