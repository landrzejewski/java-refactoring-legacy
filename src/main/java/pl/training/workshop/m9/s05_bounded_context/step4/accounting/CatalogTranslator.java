package pl.training.workshop.m9.s05_bounded_context.step4.accounting;

import pl.training.workshop.m9.s05_bounded_context.step4.catalog.CatalogProduct;
import pl.training.workshop.m9.s05_bounded_context.step4.catalog.CatalogService;

/**
 * Warstwa antykorupcyjna (anticorruption layer, slajd 9.5): jedyna klasa księgowości, która zna model katalogu.
 * Tłumaczy {@link CatalogProduct} na {@link InvoiceItem} i dokłada dane księgowości (konto przychodu).
 * Decyzja „kategoria katalogu na stawkę” należy do księgowości i jest zapisana tylko tutaj.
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
        return new InvoiceItem(product.sku(), product.displayName(), taxRateFor(product.category()),
                accounts.accountFor(product.sku()));
    }

    // reguła księgowa; kategorie, których księgowość nie zna (katalog dodaje je bez pytania), mają stawkę podstawową
    private TaxRate taxRateFor(String catalogCategory) {
        return switch (catalogCategory) {
            case "books" -> TaxRate.REDUCED_5;
            case "food" -> TaxRate.REDUCED_8;
            default -> TaxRate.STANDARD_23;
        };
    }
}
