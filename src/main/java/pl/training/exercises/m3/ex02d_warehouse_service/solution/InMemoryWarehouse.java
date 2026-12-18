package pl.training.exercises.m3.ex02d_warehouse_service.solution;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Własny magazyn sklepu: pełni wszystkie trzy role. */
public final class InMemoryWarehouse implements StockReservation, StockLevels, GoodsReceiving {
    private final Map<String, Integer> stock;

    public InMemoryWarehouse(Map<String, Integer> stock) {
        this.stock = new TreeMap<>(stock);
    }

    @Override
    public void reserve(String sku, int quantity) {
        int available = available(sku);
        if (available < quantity) {
            throw new IllegalStateException("insufficient stock for " + sku + ": " + available + " < " + quantity);
        }
        stock.put(sku, available - quantity);
    }

    @Override
    public void release(String sku, int quantity) {
        stock.merge(sku, quantity, Integer::sum);
    }

    @Override
    public List<String> lowStock(int threshold) {
        return stock.entrySet().stream()
                .filter(entry -> entry.getValue() < threshold)
                .map(entry -> entry.getKey() + " (" + entry.getValue() + " szt.)")
                .toList();
    }

    @Override
    public void receiveDelivery(String sku, int quantity) {
        stock.merge(sku, quantity, Integer::sum);
    }

    public int available(String sku) {
        return stock.getOrDefault(sku, 0);
    }
}
