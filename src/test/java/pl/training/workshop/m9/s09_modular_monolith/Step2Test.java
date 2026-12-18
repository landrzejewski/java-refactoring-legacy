package pl.training.workshop.m9.s09_modular_monolith;

import java.time.Clock;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m9.s09_modular_monolith.step2.ShopManager;

@DisplayName("m9/s09 step2")
final class Step2Test extends ModularMonolithContractTest {
    @Override
    protected ShopOperations newShop(Clock clock) {
        ShopManager.resetAll();
        return new ShopManager(clock);
    }

    @Override
    protected String variantPackage() {
        return SCENE + ".step2";
    }

    /** Sprzężenie przez bazę przeszło do kodu: cykl, który w kroku 1 był ukryty w tabelach, jest teraz widoczny. */
    @Override
    protected Set<String> expectedCycles() {
        return Set.of("loyalty <-> orders");
    }

    /** Lojalność nie czyta już wspólnej bazy - pyta właścicieli tabel. */
    @Override
    protected Set<String> expectedLoyaltyDependencies() {
        return Set.of("customers.CustomerService", "orders.OrderService");
    }
}
