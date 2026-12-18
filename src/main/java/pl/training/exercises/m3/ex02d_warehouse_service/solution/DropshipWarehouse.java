package pl.training.exercises.m3.ex02d_warehouse_service.solution;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Stany partnera dropshipping: implementuje tylko rolę, którą naprawdę pełni. Bez UnsupportedOperationException. */
public final class DropshipWarehouse implements StockLevels {
    private final Map<String, Integer> stock;

    public DropshipWarehouse(Map<String, Integer> stock) {
        this.stock = new TreeMap<>(stock);
    }

    @Override
    public List<String> lowStock(int threshold) {
        return stock.entrySet().stream()
                .filter(entry -> entry.getValue() < threshold)
                .map(entry -> entry.getKey() + " (" + entry.getValue() + " szt.)")
                .toList();
    }
}
