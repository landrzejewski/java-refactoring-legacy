package pl.training.workshop.m9.s03_packages_to_modules;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s03 step2")
final class Step2Test extends ShopModulesContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m9.s03_packages_to_modules.step2.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s03_packages_to_modules.step2";
    }

    /** Magazyn ma już wejście; zostało sięganie do tabeli punktów. Lista naruszeń tylko maleje. */
    @Override
    protected Set<String> knownViolations() {
        return Set.of(
                "orders uses loyalty.LoyaltyPointsRepository");
    }

    @Override
    protected List<String> moduleEntryPoints() {
        return List.of("inventory.Inventory");
    }
}
