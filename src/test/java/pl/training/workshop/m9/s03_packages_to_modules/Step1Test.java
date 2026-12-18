package pl.training.workshop.m9.s03_packages_to_modules;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s03 step1")
final class Step1Test extends ShopModulesContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m9.s03_packages_to_modules.step1.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s03_packages_to_modules.step1";
    }

    /** Po przeniesieniu klas bez zmian importy pokazują prawdziwe zależności: zamówienia sięgają do wnętrza magazynu i lojalności. */
    @Override
    protected Set<String> knownViolations() {
        return Set.of(
                "orders uses inventory.StockItem",
                "orders uses inventory.StockRepository",
                "orders uses loyalty.LoyaltyPointsRepository");
    }
}
