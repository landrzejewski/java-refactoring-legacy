package pl.training.exercises.m3.ex02c_read_only_catalog.solution;

import java.math.BigDecimal;
import java.util.Map;
import java.util.NoSuchElementException;

/** Migawka katalogu partnera: tylko odczyt, więc tylko {@link CatalogView}. Nie dziedziczy po katalogu własnym. */
public final class PartnerFeed implements CatalogView {
    private final String name;
    private final Map<String, BigDecimal> prices;

    public PartnerFeed(String name, Map<String, BigDecimal> prices) {
        this.name = name;
        this.prices = Map.copyOf(prices);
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
}
