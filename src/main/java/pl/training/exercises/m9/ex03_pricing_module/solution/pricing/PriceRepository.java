package pl.training.exercises.m9.ex03_pricing_module.solution.pricing;

import java.util.HashMap;
import java.util.Map;

/** Tabela cen w pamięci - jej właścicielem jest moduł cen. */
class PriceRepository {
    private final Map<String, PriceRow> prices = new HashMap<>();

    /** Zwraca wiersz albo {@code null}, gdy produkt nie ma ceny. */
    PriceRow find(String sku) {
        return prices.get(sku);
    }

    void save(PriceRow row) {
        prices.put(row.getSku(), row);
    }
}
