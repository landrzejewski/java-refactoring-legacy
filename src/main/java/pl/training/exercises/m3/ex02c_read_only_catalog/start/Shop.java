package pl.training.exercises.m3.ex02c_read_only_catalog.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m3.ex02c_read_only_catalog.Catalogs;

/** Start: promocja omija migawki partnerów przez {@code instanceof}. */
public final class Shop implements Catalogs {
    private final Map<String, Catalog> catalogs = new LinkedHashMap<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Shop() {
    }

    @Override
    public void addOwnCatalog(String name, Map<String, BigDecimal> prices) {
        catalogs.put(name, new Catalog(name, prices));
    }

    @Override
    public void addPartnerFeed(String name, Map<String, BigDecimal> prices) {
        catalogs.put(name, new ReadOnlyCatalog(name, prices));
    }

    @Override
    public BigDecimal price(String catalog, String sku) {
        return catalogs.get(catalog).price(sku);
    }

    @Override
    public void discountAll(int percent) {
        BigDecimal factor = BigDecimal.valueOf(100 - percent).movePointLeft(2);
        for (Catalog catalog : catalogs.values()) {
            if (catalog instanceof ReadOnlyCatalog) {
                continue;
            }
            for (String sku : catalog.skus()) {
                catalog.changePrice(sku, catalog.price(sku).multiply(factor).setScale(2, RoundingMode.HALF_UP));
            }
        }
    }
}
