package pl.training.workshop.m9.s05_bounded_context.step2.shared;

import java.util.LinkedHashMap;
import java.util.Map;

/** Wspólna tabela produktów: czyta ją i zapisuje każdy dział. */
public class ProductRepository {
    private final Map<String, Product> products = new LinkedHashMap<>();

    public void save(Product product) {
        products.put(product.getSku(), product);
    }

    public Product find(String sku) {
        Product product = products.get(sku);
        if (product == null) {
            throw new IllegalArgumentException("unknown product " + sku);
        }
        return product;
    }
}
