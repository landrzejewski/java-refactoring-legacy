package pl.training.workshop.m9.s05_bounded_context;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/s05 step1")
final class Step1Test extends BoundedContextContractTest {
    @Override
    protected ShopOperations newShop() {
        return new pl.training.workshop.m9.s05_bounded_context.step1.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s05_bounded_context.step1";
    }

    // stan bazowy zapadki: własny model księgowości jeszcze niczego nie odcina
    @Override
    protected Set<String> accountingForeignTypes() {
        return Set.of(
                "CorrectionService uses shared.Product", "CorrectionService uses shared.ProductRepository",
                "InvoiceService uses shared.Product", "InvoiceService uses shared.ProductRepository",
                "ProformaService uses shared.Product", "ProformaService uses shared.ProductRepository");
    }

    @Override
    protected Set<String> sharedKernelTypes() {
        return Set.of("shared.Money", "shared.Product", "shared.ProductRepository");
    }

    @Override
    protected Set<String> categoryRuleFiles() {
        return Set.of("CorrectionService", "InvoiceService", "ProformaService");
    }
}
