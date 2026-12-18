package pl.training.workshop.m9.s09_modular_monolith;

import java.time.Clock;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m9.s09_modular_monolith.step3.ShopManager;

@DisplayName("m9/s09 step3")
final class Step3Test extends ModularMonolithContractTest {
    @Override
    protected ShopOperations newShop(Clock clock) {
        ShopManager.resetAll();
        return new ShopManager(clock);
    }

    @Override
    protected String variantPackage() {
        return SCENE + ".step3";
    }

    /** Zdarzenia: lojalność zna tylko zdarzenia zamówień, zamówienia nie znają lojalności - brak cyklu. */
    @Override
    protected Set<String> expectedLoyaltyDependencies() {
        return Set.of("common.DomainEvents", "customers.CustomerService", "orders.ItemReturned", "orders.OrderPaid");
    }
}
