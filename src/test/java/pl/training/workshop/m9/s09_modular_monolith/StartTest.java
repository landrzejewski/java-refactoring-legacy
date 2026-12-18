package pl.training.workshop.m9.s09_modular_monolith;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m9.s09_modular_monolith.start.ShopManager;

@DisplayName("m9/s09 start")
final class StartTest extends ModularMonolithContractTest {
    @Override
    protected ShopOperations newShop(Clock clock) {
        ShopManager.resetAll();
        return new ShopManager(clock);
    }

    @Override
    protected String variantPackage() {
        return SCENE + ".start";
    }
}
