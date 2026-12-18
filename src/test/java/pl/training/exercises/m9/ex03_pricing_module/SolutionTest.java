package pl.training.exercises.m9.ex03_pricing_module;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("m9/ex03 solution")
final class SolutionTest extends PricingModuleContractTest {
    @Override
    protected Storefront newStore() {
        return new pl.training.exercises.m9.ex03_pricing_module.solution.StoreApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex03_pricing_module.solution";
    }

    @Override
    protected Set<String> knownViolations() {
        return Set.of();
    }

    @Override
    protected List<String> moduleEntryPoints() {
        return List.of("pricing.Pricing", "catalog.Catalog", "cart.Cart");
    }

    @ParameterizedTest(name = "{0} nie jest publiczna")
    @ValueSource(strings = {"pricing.PriceRepository", "pricing.PriceRow", "catalog.ProductRepository", "catalog.Product"})
    @DisplayName("wnętrze modułów jest pakietowe")
    void moduleInternalsAreNotPublic(String type) throws ClassNotFoundException {
        assertFalse(Modifier.isPublic(Class.forName(variantPackage() + "." + type).getModifiers()));
    }
}
