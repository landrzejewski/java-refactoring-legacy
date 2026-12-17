package pl.training.exercises.m5.ex03_warehouse.start;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class StockLog extends ArrayList<StockMovement> {

    private final Map<String, Integer> balances = new TreeMap<>();

    @Override
    public boolean add(StockMovement movement) {
        balances.merge(movement.sku(), movement.quantity(), Integer::sum);
        return super.add(movement);
    }

    @Override
    public boolean addAll(Collection<? extends StockMovement> movements) {
        for (StockMovement movement : movements) {
            balances.merge(movement.sku(), movement.quantity(), Integer::sum);
        }
        return super.addAll(movements);
    }

    @Override
    public StockMovement remove(int index) {
        StockMovement removed = super.remove(index);
        balances.merge(removed.sku(), -removed.quantity(), Integer::sum);
        return removed;
    }

    public int balanceOf(String sku) {
        return balances.getOrDefault(sku, 0);
    }

    public Set<String> skus() {
        return balances.keySet();
    }
}
