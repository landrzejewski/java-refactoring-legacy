package pl.training.exercises.m9.ex01_store_modules.solution.catalog;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

final class ProductRepository {

    private final Map<String, Product> products = new LinkedHashMap<>();

    void save(Product product) {
        products.put(product.sku(), product);
    }

    Optional<Product> find(String sku) {
        return Optional.ofNullable(products.get(sku));
    }
}
