package pl.training.exercises.m3.ex02c_read_only_catalog.solution;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/** Własny katalog sklepu. */
public final class OwnCatalog implements EditableCatalog {
    private final String name;
    private final Map<String, BigDecimal> prices;

    public OwnCatalog(String name, Map<String, BigDecimal> prices) {
        this.name = name;
        this.prices = new HashMap<>(prices);
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public BigDecimal price(String sku) {
        BigDecimal price = prices.get(sku);
        if (price == null) {
            throw new NoSuchElementException("unknown sku " + sku + " in " + name);
        }
        return price;
    }

    @Override
    public Iterable<String> skus() {
        return prices.keySet();
    }

    @Override
    public void changePrice(String sku, BigDecimal newPrice) {
        price(sku);
        if (newPrice.signum() <= 0) {
            throw new IllegalArgumentException("price must be positive: " + newPrice);
        }
        prices.put(sku, newPrice);
    }
}
