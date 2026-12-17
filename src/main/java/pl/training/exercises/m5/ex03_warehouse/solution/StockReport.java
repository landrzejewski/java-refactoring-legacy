package pl.training.exercises.m5.ex03_warehouse.solution;

import java.util.List;

public class StockReport {

    private final StockHistory history;

    public StockReport(StockHistory history) {
        this.history = history;
    }

    public String stockCard(String sku) {
        StringBuilder card = new StringBuilder("Karta " + sku + "\n");
        for (StockMovement movement : history.movementsOf(sku)) {
            card.append(signed(movement.quantity())).append("\n");
        }
        return card.append("Stan: ").append(history.balanceOf(sku)).append("\n").toString();
    }

    public String lowStock(int threshold) {
        List<String> entries = history.skus().stream()
                .filter(sku -> history.balanceOf(sku) < threshold)
                .map(sku -> sku + " (" + history.balanceOf(sku) + ")")
                .toList();
        return "Niski stan: " + (entries.isEmpty() ? "brak" : String.join(", ", entries));
    }

    private static String signed(int quantity) {
        return quantity > 0 ? "+" + quantity : String.valueOf(quantity);
    }
}
