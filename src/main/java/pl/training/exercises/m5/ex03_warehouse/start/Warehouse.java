package pl.training.exercises.m5.ex03_warehouse.start;

import java.util.List;

import pl.training.exercises.m5.ex03_warehouse.DeliveryLine;
import pl.training.exercises.m5.ex03_warehouse.WarehouseService;

public class Warehouse implements WarehouseService {

    private final StockLog log = new StockLog();
    private final StockReport report = new StockReport(log);

    @Override
    public void receive(String sku, int quantity) {
        requirePositive(quantity);
        log.add(new StockMovement(sku, quantity));
    }

    @Override
    public void issue(String sku, int quantity) {
        requirePositive(quantity);
        if (log.balanceOf(sku) < quantity) {
            throw new IllegalStateException("Za malo towaru " + sku + ": " + log.balanceOf(sku) + " < " + quantity);
        }
        log.add(new StockMovement(sku, -quantity));
    }

    @Override
    public void receiveDelivery(List<DeliveryLine> lines) {
        for (DeliveryLine line : lines) {
            requirePositive(line.quantity());
        }
        log.addAll(lines.stream().map(line -> new StockMovement(line.sku(), line.quantity())).toList());
    }

    @Override
    public void cancelLast() {
        if (log.isEmpty()) {
            throw new IllegalStateException("Brak ruchow do cofniecia");
        }
        log.remove(log.size() - 1);
    }

    @Override
    public int balance(String sku) {
        return log.balanceOf(sku);
    }

    @Override
    public String stockCard(String sku) {
        return report.stockCard(sku);
    }

    @Override
    public String lowStockReport(int threshold) {
        return report.lowStock(threshold);
    }

    private static void requirePositive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Ilosc musi byc dodatnia: " + quantity);
        }
    }
}
