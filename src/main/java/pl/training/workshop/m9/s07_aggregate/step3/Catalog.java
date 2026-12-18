package pl.training.workshop.m9.s07_aggregate.step3;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Katalog produktów w pamięci. */
class Catalog {
    private final Map<String, Product> products = new LinkedHashMap<>();

    Catalog(Map<String, BigDecimal> prices) {
        prices.forEach((sku, price) -> products.put(sku, new Product(sku, new Money(price))));
    }

    Product find(String sku) {
        Product product = products.get(sku);
        if (product == null) {
            throw new IllegalArgumentException("unknown product " + sku);
        }
        return product;
    }
}
