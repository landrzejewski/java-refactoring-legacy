package pl.training.workshop.m4.s04_rename;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s04_rename.step4.CheckoutModule;
import pl.training.workshop.m4.s04_rename.step4.LoySrv;

@DisplayName("m4/s04 step4")
final class Step4Test extends RenameContractTest {
    @Override
    protected LoyaltyApi newLoyalty(Properties config) {
        return new LoySrv(config);
    }

    @Override
    protected Checkout newCheckout(LoyaltyApi loyalty) {
        return new CheckoutModule((LoySrv) loyalty);
    }

    @Override
    protected boolean publicMethodMigrated() {
        return true;
    }
}
