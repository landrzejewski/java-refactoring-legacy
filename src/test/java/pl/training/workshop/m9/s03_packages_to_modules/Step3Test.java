package pl.training.workshop.m9.s03_packages_to_modules;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s03 step3")
final class Step3Test extends ShopModulesContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m9.s03_packages_to_modules.step3.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s03_packages_to_modules.step3";
    }

    @Override
    protected Set<String> knownViolations() {
        return Set.of();
    }

    @Override
    protected List<String> moduleEntryPoints() {
        return List.of("inventory.Inventory", "loyalty.Loyalty");
    }
}
