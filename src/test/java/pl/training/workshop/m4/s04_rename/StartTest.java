package pl.training.workshop.m4.s04_rename;

import java.util.Properties;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s04_rename.start.CheckoutModule;
import pl.training.workshop.m4.s04_rename.start.LoySrv;

@DisplayName("m4/s04 start")
final class StartTest extends RenameContractTest {
    @Override
    protected LoyaltyApi newLoyalty(Properties config) {
        return new LoySrv(config);
    }

    @Override
    protected Checkout newCheckout(LoyaltyApi loyalty) {
        return new CheckoutModule((LoySrv) loyalty);
    }
}
