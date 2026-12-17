package pl.training.exercises.m9.ex01_store_modules.start.repository;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m9.ex01_store_modules.start.model.Product;

public class ProductRepository {

    private final Map<String, Product> products = new LinkedHashMap<>();

    public void save(Product product) {
        products.put(product.getSku(), product);
    }

    public Product findBySku(String sku) {
        return products.get(sku);
    }
}
