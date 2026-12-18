package pl.training.exercises.m3.ex02d_warehouse_service.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m3.ex02d_warehouse_service.Purchasing;

/** Zakupy: używa tylko {@code lowStock}, a zależy od całego {@link WarehouseService}. Konstruktor używany przez testy. */
public final class PurchasingPlanner implements Purchasing {
    private final List<WarehouseService> warehouses;

    public PurchasingPlanner(List<WarehouseService> warehouses) {
        this.warehouses = warehouses;
    }

    @Override
    public List<String> reorderList(int threshold) {
        List<String> result = new ArrayList<>();
        for (WarehouseService warehouse : warehouses) {
            result.addAll(warehouse.lowStock(threshold));
        }
        return result;
    }
}
