package pl.training.workshop.m9.s05_bounded_context;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s05 step2")
final class Step2Test extends BoundedContextContractTest {
    @Override
    protected ShopOperations newShop() {
        return new pl.training.workshop.m9.s05_bounded_context.step2.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s05_bounded_context.step2";
    }

    // stan bazowy zapadki: faktura korzysta z tłumacza, korekta i pro forma jeszcze nie
    @Override
    protected Set<String> accountingForeignTypes() {
        return Set.of(
                "CatalogTranslator uses shared.Product", "CatalogTranslator uses shared.ProductRepository",
                "CorrectionService uses shared.Product", "CorrectionService uses shared.ProductRepository",
                "ProformaService uses shared.Product", "ProformaService uses shared.ProductRepository");
    }

    @Override
    protected Set<String> sharedKernelTypes() {
        return Set.of("shared.Money", "shared.Product", "shared.ProductRepository");
    }

    @Override
    protected Set<String> categoryRuleFiles() {
        return Set.of("CatalogTranslator", "CorrectionService", "ProformaService");
    }
}
