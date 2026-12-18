package pl.training.workshop.m9.s05_bounded_context.step5.accounting;

import pl.training.workshop.m9.s05_bounded_context.step5.catalog.CatalogProduct;
import pl.training.workshop.m9.s05_bounded_context.step5.catalog.CatalogService;

/**
 * Warstwa antykorupcyjna (anticorruption layer, slajd 9.5): jedyna klasa księgowości, która zna model katalogu.
 * Tłumaczy {@link CatalogProduct} na {@link InvoiceItem} i dokłada dane księgowości (konto przychodu).
 * Decyzja „kategoria katalogu na stawkę” należy do księgowości i jest zapisana tylko tutaj.
 *
 * <p>Krok 5: katalog zmienił model (v2). Zmieniła się tylko ta klasa - usługi księgowe są identyczne jak w kroku 4.
 */
public final class CatalogTranslator {
    private final CatalogService catalog;
    private final RevenueAccounts accounts;

    public CatalogTranslator(CatalogService catalog, RevenueAccounts accounts) {
        this.catalog = catalog;
        this.accounts = accounts;
    }

    public InvoiceItem itemFor(String sku) {
        return toInvoiceItem(catalog.find(sku));
    }

    InvoiceItem toInvoiceItem(CatalogProduct product) {
        return new InvoiceItem(product.sku(), product.title(), taxRateFor(product.categoryId()),
                accounts.accountFor(product.sku()));
    }

    // reguła księgowa; kategorie, których księgowość nie zna (katalog dodaje je bez pytania), mają stawkę podstawową
    private TaxRate taxRateFor(String catalogCategoryId) {
        return switch (catalogCategoryId) {
            case "C-10" -> TaxRate.REDUCED_5; // książki
            case "C-20" -> TaxRate.REDUCED_8; // żywność
            default -> TaxRate.STANDARD_23;
        };
    }
}
