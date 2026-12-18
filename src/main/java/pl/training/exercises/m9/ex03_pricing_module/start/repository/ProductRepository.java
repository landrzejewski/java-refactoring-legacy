package pl.training.exercises.m9.ex03_pricing_module.start.repository;

import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m9.ex03_pricing_module.start.model.Product;

/** Tabela produktów w pamięci. */
public class ProductRepository {
    private final Map<String, Product> products = new HashMap<>();

    public Product find(String sku) {
        return products.get(sku);
    }

    public void save(Product product) {
        products.put(product.getSku(), product);
    }
}
