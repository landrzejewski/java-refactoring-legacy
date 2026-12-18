package pl.training.workshop.m4.s04_rename;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s04_rename.step1.CheckoutModule;
import pl.training.workshop.m4.s04_rename.step1.LoySrv;

@DisplayName("m4/s04 step1")
final class Step1Test extends RenameContractTest {
    @Override
    protected LoyaltyApi newLoyalty(Properties config) {
        return new LoySrv(config);
    }

    @Override
    protected Checkout newCheckout(LoyaltyApi loyalty) {
        return new CheckoutModule((LoySrv) loyalty);
    }
}
