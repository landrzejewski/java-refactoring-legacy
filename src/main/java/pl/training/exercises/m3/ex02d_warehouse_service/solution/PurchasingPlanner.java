package pl.training.exercises.m3.ex02d_warehouse_service.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m3.ex02d_warehouse_service.Purchasing;

/** Zakupy: zależą tylko od roli {@link StockLevels}. Konstruktor używany przez testy. */
public final class PurchasingPlanner implements Purchasing {
    private final List<StockLevels> warehouses;

    public PurchasingPlanner(List<StockLevels> warehouses) {
        this.warehouses = warehouses;
    }

    @Override
    public List<String> reorderList(int threshold) {
        List<String> result = new ArrayList<>();
        for (StockLevels warehouse : warehouses) {
            result.addAll(warehouse.lowStock(threshold));
        }
        return result;
    }
}
