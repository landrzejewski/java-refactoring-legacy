package pl.training.workshop.m9.s09_modular_monolith;

import java.time.Clock;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m9.s09_modular_monolith.step1.ShopManager;

@DisplayName("m9/s09 step1")
final class Step1Test extends ModularMonolithContractTest {
    @Override
    protected ShopOperations newShop(Clock clock) {
        ShopManager.resetAll();
        return new ShopManager(clock);
    }

    @Override
    protected String variantPackage() {
        return SCENE + ".step1";
    }

    /** Po przeniesieniu do pakietów import ujawnia zależność od wspólnej bazy - czyta cudze tabele. */
    @Override
    protected Set<String> expectedLoyaltyDependencies() {
        return Set.of("common.LegacyDb");
    }
}
