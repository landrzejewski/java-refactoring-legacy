package pl.training.workshop.m3.s03_cohesion_coupling.start;

import java.util.HashMap;
import java.util.Map;

/** Magazyn: kod, region i pozycje. */
class Warehouse {
    private final String code;
    private final String region;
    private final Map<String, StockItem> items = new HashMap<>();

    Warehouse(String code, String region) {
        this.code = code;
        this.region = region;
    }

    String getCode() {
        return code;
    }

    String getRegion() {
        return region;
    }

    StockItem item(String sku) {
        return items.computeIfAbsent(sku, key -> new StockItem(key, 0));
    }
}
