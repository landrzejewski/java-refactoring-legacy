package pl.training.exercises.m5.ex05_stock_availability;

import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m5.ex05_stock_availability.solution.StockAvailability;

/** Fake roli {@code StockAvailability}: mapa stanów zamiast magazynu z zegarem i dziennikiem ruchów. */
final class FakeStockAvailability implements StockAvailability {
    private final Map<String, Integer> available = new HashMap<>();

    FakeStockAvailability(Map<String, Integer> stock) {
        available.putAll(stock);
    }

    @Override
    public int available(String sku) {
        return available.getOrDefault(sku, 0);
    }

    @Override
    public void reserve(String orderId, String sku, int quantity) {
        if (available(sku) < quantity) {
            throw new IllegalStateException("insufficient stock for " + sku);
        }
        available.merge(sku, -quantity, Integer::sum);
    }
}
