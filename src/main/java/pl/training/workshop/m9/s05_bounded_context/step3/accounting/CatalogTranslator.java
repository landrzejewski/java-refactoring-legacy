package pl.training.workshop.m9.s05_bounded_context.step3.accounting;

import pl.training.workshop.m9.s05_bounded_context.step3.shared.Product;
import pl.training.workshop.m9.s05_bounded_context.step3.shared.ProductRepository;

/**
 * Warstwa antykorupcyjna (anticorruption layer, slajd 9.5): jedyna klasa księgowości, która zna model katalogu.
 * Tłumaczy produkt katalogu na {@link InvoiceItem}. Decyzja „kategoria katalogu na stawkę” należy
 * do księgowości i jest zapisana tylko tutaj.
 */
public final class CatalogTranslator {
    private final ProductRepository products;

    public CatalogTranslator(ProductRepository products) {
        this.products = products;
    }

    public InvoiceItem itemFor(String sku) {
        return toInvoiceItem(products.find(sku));
    }

    InvoiceItem toInvoiceItem(Product product) {
        return new InvoiceItem(product.getSku(), product.getName(), taxRateFor(product.getCategory()),
                product.getRevenueAccount());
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
