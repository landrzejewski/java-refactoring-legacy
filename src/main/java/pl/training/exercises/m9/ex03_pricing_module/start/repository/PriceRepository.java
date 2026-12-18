package pl.training.exercises.m9.ex03_pricing_module.start.repository;

import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m9.ex03_pricing_module.start.model.PriceRow;

/** Tabela cen w pamięci. Publiczna, więc czyta ją każda usługa, która potrzebuje ceny. */
public class PriceRepository {
    private final Map<String, PriceRow> prices = new HashMap<>();

    /** Zwraca wiersz albo {@code null}, gdy produkt nie ma ceny. */
    public PriceRow find(String sku) {
        return prices.get(sku);
    }

    public void save(PriceRow row) {
        prices.put(row.getSku(), row);
    }
}
