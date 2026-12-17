package pl.training.exercises.m5.ex03_warehouse.start;

import java.util.ArrayList;
import java.util.List;

public class StockReport {

    private final StockLog log;

    public StockReport(StockLog log) {
        this.log = log;
    }

    public String stockCard(String sku) {
        StringBuilder card = new StringBuilder("Karta " + sku + "\n");
        for (StockMovement movement : log) {
            if (movement.sku().equals(sku)) {
                if (movement.quantity() > 0) {
                    card.append("+");
                }
                card.append(movement.quantity()).append("\n");
            }
        }
        return card.append("Stan: ").append(log.balanceOf(sku)).append("\n").toString();
    }

    public String lowStock(int threshold) {
        List<String> entries = new ArrayList<>();
        for (String sku : log.skus()) {
            int balance = log.balanceOf(sku);
            if (balance < threshold) {
                entries.add(sku + " (" + balance + ")");
            }
        }
        return "Niski stan: " + (entries.isEmpty() ? "brak" : String.join(", ", entries));
    }
}
