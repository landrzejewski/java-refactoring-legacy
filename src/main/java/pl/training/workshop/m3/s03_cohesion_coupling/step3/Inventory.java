package pl.training.workshop.m3.s03_cohesion_coupling.step3;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Wszystkie magazyny w kolejności dodania. */
class Inventory {
    private final Map<String, Warehouse> warehouses = new LinkedHashMap<>();

    Warehouse warehouse(String code, String region) {
        return warehouses.computeIfAbsent(code, key -> new Warehouse(key, region));
    }

    Warehouse warehouse(String code) {
        return warehouses.get(code);
    }

    Collection<Warehouse> all() {
        return warehouses.values();
    }
}
