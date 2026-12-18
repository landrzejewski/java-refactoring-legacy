package pl.training.workshop.m9.s03_packages_to_modules;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s03 start")
final class StartTest extends ShopModulesContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m9.s03_packages_to_modules.start.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s03_packages_to_modules.start";
    }

    /** Pakiety techniczne: „moduły” to warstwy, więc raport mówi tylko, że usługi używają repozytoriów - nie mówi, który obszar biznesu sięga do którego. */
    @Override
    protected Set<String> knownViolations() {
        return Set.of(
                "controller uses service.OrderService",
                "repository uses model.Order",
                "repository uses model.StockItem",
                "service uses model.Order",
                "service uses model.StockItem",
                "service uses repository.LoyaltyPointsRepository",
                "service uses repository.OrderRepository",
                "service uses repository.StockRepository");
    }
}
