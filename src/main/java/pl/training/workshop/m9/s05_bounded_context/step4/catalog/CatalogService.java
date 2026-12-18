package pl.training.workshop.m9.s05_bounded_context.step4.catalog;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.m9.s05_bounded_context.step4.shared.Money;

/** Katalog: przechowuje tylko to, co jest produktem w jego znaczeniu, i publikuje {@link CatalogProduct}. */
public class CatalogService {
    private final Map<String, CatalogProduct> products = new LinkedHashMap<>();

    public void register(String sku, String name, String category, Money listPrice) {
        products.put(sku, new CatalogProduct(sku, name, category, listPrice));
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
        return product.displayName() + " - " + product.listPrice() + " zł";
    }
}
