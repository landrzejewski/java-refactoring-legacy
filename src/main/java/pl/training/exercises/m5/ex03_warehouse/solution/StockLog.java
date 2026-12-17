package pl.training.exercises.m5.ex03_warehouse.solution;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class StockLog implements StockHistory {

    private final List<StockMovement> movements = new ArrayList<>();
    private final Map<String, Integer> balances = new TreeMap<>();

    public void record(StockMovement movement) {
        movements.add(movement);
        balances.merge(movement.sku(), movement.quantity(), Integer::sum);
    }

    public void recordAll(Collection<StockMovement> newMovements) {
        newMovements.forEach(this::record);
    }

    public void undoLast() {
        if (movements.isEmpty()) {
            throw new IllegalStateException("Brak ruchow do cofniecia");
        }
        StockMovement last = movements.removeLast();
        balances.merge(last.sku(), -last.quantity(), Integer::sum);
    }

    @Override
    public int balanceOf(String sku) {
        return balances.getOrDefault(sku, 0);
    }

    @Override
    public List<StockMovement> movementsOf(String sku) {
        return movements.stream().filter(movement -> movement.sku().equals(sku)).toList();
    }

    @Override
    public List<String> skus() {
        return List.copyOf(balances.keySet());
    }
}
