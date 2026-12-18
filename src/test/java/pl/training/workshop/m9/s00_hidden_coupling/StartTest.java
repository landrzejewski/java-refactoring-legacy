package pl.training.workshop.m9.s00_hidden_coupling;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s00 start")
final class StartTest extends HiddenCouplingContractTest {
    @Override
    protected Shop newShop(Database db, PaymentGateway gateway) {
        return new pl.training.workshop.m9.s00_hidden_coupling.start.ShopApp(db, gateway);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s00_hidden_coupling.start";
    }
}
