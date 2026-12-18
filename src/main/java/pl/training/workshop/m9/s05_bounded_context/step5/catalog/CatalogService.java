package pl.training.workshop.m9.s05_bounded_context.step5.catalog;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.m9.s05_bounded_context.step5.shared.Money;

/** Katalog v2: nowa taksonomia kategorii. Stare etykiety z formularza tłumaczy na kody we własnym zakresie. */
public class CatalogService {
    private static final Map<String, String> CATEGORY_IDS = Map.of("books", "C-10", "food", "C-20", "electronics", "C-30");

    private final Map<String, CatalogProduct> products = new LinkedHashMap<>();

    public void register(String sku, String name, String category, Money listPrice) {
        products.put(sku, new CatalogProduct(sku, name, CATEGORY_IDS.getOrDefault(category, "C-99"), listPrice));
    }

    public CatalogProduct find(String sku) {
        CatalogProduct product = products.get(sku);
        if (product == null) {
            throw new IllegalArgumentException("unknown product " + sku);
        }
        return product;
    }

    public String productPage(String sku) {
        CatalogProduct product = find(sku);
        return product.title() + " - " + product.listPrice() + " zł";
    }
}
