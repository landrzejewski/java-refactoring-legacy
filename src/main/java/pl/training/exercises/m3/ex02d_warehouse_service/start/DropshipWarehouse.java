package pl.training.exercises.m3.ex02d_warehouse_service.start;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Stany partnera dropshipping: sklep tylko je odczytuje. Gruby interfejs zmusza do trzech metod bez sensu,
 * zakończonych {@code UnsupportedOperationException} - to już naruszenie LSP.
 */
public final class DropshipWarehouse implements WarehouseService {
    private final Map<String, Integer> stock;

    public DropshipWarehouse(Map<String, Integer> stock) {
        this.stock = new TreeMap<>(stock);
    }

    @Override
    public void reserve(String sku, int quantity) {
        throw new UnsupportedOperationException("dropship partner manages its own reservations");
    }

    @Override
    public void release(String sku, int quantity) {
        throw new UnsupportedOperationException("dropship partner manages its own reservations");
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
        throw new UnsupportedOperationException("deliveries go directly to the partner");
    }
}
