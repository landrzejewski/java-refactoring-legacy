package pl.training.workshop.m9.s05_bounded_context;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s05 step3")
final class Step3Test extends BoundedContextContractTest {
    @Override
    protected ShopOperations newShop() {
        return new pl.training.workshop.m9.s05_bounded_context.step3.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s05_bounded_context.step3";
    }

    // stan bazowy zapadki: model katalogu zna już tylko tłumacz, ale Product nadal leży we wspólnym jądrze
    @Override
    protected Set<String> accountingForeignTypes() {
        return Set.of("CatalogTranslator uses shared.Product", "CatalogTranslator uses shared.ProductRepository");
    }

    @Override
    protected Set<String> sharedKernelTypes() {
        return Set.of("shared.Money", "shared.Product", "shared.ProductRepository");
    }
}
