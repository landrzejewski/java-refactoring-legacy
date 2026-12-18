package pl.training.workshop.m9.s03_packages_to_modules;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("m9/s03 step4")
final class Step4Test extends ShopModulesContractTest {
    @Override
    protected Shop newShop() {
        return new pl.training.workshop.m9.s03_packages_to_modules.step4.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s03_packages_to_modules.step4";
    }

    @Override
    protected Set<String> knownViolations() {
        return Set.of();
    }

    @Override
    protected List<String> moduleEntryPoints() {
        return List.of("inventory.Inventory", "loyalty.Loyalty");
    }

    /**
     * Tylko krok 4: wnętrze modułów nie jest publiczne, więc import repozytorium z innego modułu się nie skompiluje.
     * Łapie naiwny ruch „zostawię public, test architektury i tak pilnuje”.
     */
    @ParameterizedTest(name = "{0} nie jest publiczna")
    @ValueSource(strings = {"inventory.StockRepository", "inventory.StockItem", "loyalty.LoyaltyPointsRepository",
            "orders.OrderService", "orders.OrderRepository", "orders.Order"})
    @DisplayName("klasy wewnętrzne modułów są pakietowe")
    void moduleInternalsAreNotPublic(String type) throws ClassNotFoundException {
        assertFalse(Modifier.isPublic(Class.forName(variantPackage() + "." + type).getModifiers()));
    }

    @ParameterizedTest(name = "{0} jest publiczne")
    @ValueSource(strings = {"inventory.Inventory", "inventory.StockLevel", "loyalty.Loyalty", "orders.OrderController"})
    @DisplayName("wejścia modułów i model opublikowany pozostają publiczne")
    void moduleEntryPointsArePublic(String type) throws ClassNotFoundException {
        assertTrue(Modifier.isPublic(Class.forName(variantPackage() + "." + type).getModifiers()));
    }
}
