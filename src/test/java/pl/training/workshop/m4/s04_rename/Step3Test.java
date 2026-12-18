package pl.training.workshop.m4.s04_rename;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s04_rename.step3.CheckoutModule;
import pl.training.workshop.m4.s04_rename.step3.LoySrv;

@DisplayName("m4/s04 step3")
final class Step3Test extends RenameContractTest {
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
