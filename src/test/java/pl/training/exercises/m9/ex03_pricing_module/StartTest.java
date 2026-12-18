package pl.training.exercises.m9.ex03_pricing_module;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex03 start")
final class StartTest extends PricingModuleContractTest {
    @Override
    protected Storefront newStore() {
        return new pl.training.exercises.m9.ex03_pricing_module.start.StoreApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex03_pricing_module.start";
    }

    /**
     * Stan bazowy pakietów technicznych. Gdy przeniesiesz klasy do modułów, test pokaże nowe, prawdziwe
     * naruszenia (np. {@code catalog uses pricing.PriceRepository}) - zapisz je tu i usuwaj po kolei.
     */
    @Override
    protected Set<String> knownViolations() {
        return Set.of(
                "repository uses model.PriceRow",
                "repository uses model.Product",
                "service uses model.PriceRow",
                "service uses model.Product",
                "service uses repository.PriceRepository",
                "service uses repository.ProductRepository");
    }
}
