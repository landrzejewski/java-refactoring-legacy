package pl.training.exercises.m3.ex02c_read_only_catalog.start;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Katalog z cenami. Kontrakt {@code changePrice}: warunek wstępny - znany SKU i cena dodatnia; warunek
 * końcowy - {@code price(sku)} zwraca nową cenę.
 */
public class Catalog {
    private final String name;
    private final Map<String, BigDecimal> prices;

    public Catalog(String name, Map<String, BigDecimal> prices) {
        this.name = name;
        this.prices = new HashMap<>(prices);
    }

    public String name() {
        return name;
    }

    public BigDecimal price(String sku) {
        BigDecimal price = prices.get(sku);
        if (price == null) {
            throw new NoSuchElementException("unknown sku " + sku + " in " + name);
        }
        return price;
    }

    public Iterable<String> skus() {
        return prices.keySet();
    }

    public void changePrice(String sku, BigDecimal newPrice) {
        price(sku);
        if (newPrice.signum() <= 0) {
            throw new IllegalArgumentException("price must be positive: " + newPrice);
        }
        prices.put(sku, newPrice);
    }
}
