package pl.training.workshop.m7.s12_middle_man;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s12 start")
final class StartTest extends MiddleManContractTest {
    @Override
    protected ShopFront newShop(CustomerRepository repository) {
        return new pl.training.workshop.m7.s12_middle_man.start.Shop(repository);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m7.s12_middle_man.start";
    }

    @Override
    protected boolean printerKnowsAddressStructure() {
        return true;
    }
}
