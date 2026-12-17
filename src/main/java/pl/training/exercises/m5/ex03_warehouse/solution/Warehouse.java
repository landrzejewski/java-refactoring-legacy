package pl.training.exercises.m5.ex03_warehouse.solution;

import java.util.List;

import pl.training.exercises.m5.ex03_warehouse.DeliveryLine;
import pl.training.exercises.m5.ex03_warehouse.WarehouseService;

public class Warehouse implements WarehouseService {

    private final StockLog log = new StockLog();
    private final StockReport report = new StockReport(log);

    @Override
    public void receive(String sku, int quantity) {
        requirePositive(quantity);
        log.record(new StockMovement(sku, quantity));
    }

    @Override
    public void issue(String sku, int quantity) {
        requirePositive(quantity);
        int balance = log.balanceOf(sku);
        if (balance < quantity) {
            throw new IllegalStateException("Za malo towaru " + sku + ": " + balance + " < " + quantity);
        }
        log.record(new StockMovement(sku, -quantity));
    }

    @Override
    public void receiveDelivery(List<DeliveryLine> lines) {
        lines.forEach(line -> requirePositive(line.quantity()));
        log.recordAll(lines.stream().map(line -> new StockMovement(line.sku(), line.quantity())).toList());
    }

    @Override
    public void cancelLast() {
        log.undoLast();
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
