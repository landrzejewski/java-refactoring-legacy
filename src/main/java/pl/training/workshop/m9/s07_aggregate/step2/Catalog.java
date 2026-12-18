package pl.training.workshop.m9.s07_aggregate.step2;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Katalog produktów w pamięci. */
class Catalog {
    private final Map<String, Product> products = new LinkedHashMap<>();

    Catalog(Map<String, BigDecimal> prices, Map<String, Integer> stock) {
        prices.forEach((sku, price) -> products.put(sku, new Product(sku, new Money(price), stock.getOrDefault(sku, 0))));
    }

    Product find(String sku) {
        Product product = products.get(sku);
        if (product == null) {
            throw new IllegalArgumentException("unknown product " + sku);
        }
        return product;
    }
}
