package pl.training.workshop.m9.s00_hidden_coupling;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s00 step2")
final class Step2Test extends HiddenCouplingContractTest {
    @Override
    protected Shop newShop(Database db, PaymentGateway gateway) {
        return new pl.training.workshop.m9.s00_hidden_coupling.step2.ShopApp(db, gateway);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s00_hidden_coupling.step2";
    }

    @Override
    protected int documentationLevel() {
        return 2;
    }

    @Override
    protected CouplingDocumentation documentation() {
        return new pl.training.workshop.m9.s00_hidden_coupling.step2.CouplingMap();
    }
}
