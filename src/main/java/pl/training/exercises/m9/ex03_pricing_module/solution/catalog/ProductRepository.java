package pl.training.exercises.m9.ex03_pricing_module.solution.catalog;

import java.util.HashMap;
import java.util.Map;

/** Tabela produktów w pamięci. */
class ProductRepository {
    private final Map<String, Product> products = new HashMap<>();

    Product find(String sku) {
        return products.get(sku);
    }

    void save(Product product) {
        products.put(product.getSku(), product);
    }
}
