package pl.training.exercises.m9.ex06_stock_ownership.solution.reports;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m9.ex06_stock_ownership.solution.inventory.Inventory;
import pl.training.exercises.m9.ex06_stock_ownership.solution.inventory.StockLevel;

/** Raport stanów czyta model opublikowany magazynu i nie zna kolumn jego tabeli. */
public class StockReport {
    private final Inventory inventory;

    public StockReport(Inventory inventory) {
        this.inventory = inventory;
    }

    public String render() {
        StringBuilder report = new StringBuilder("STAN MAGAZYNU\n");
        List<String> low = new ArrayList<>();
        for (StockLevel level : inventory.levels()) {
            report.append(level.sku()).append(';').append(level.name()).append(';').append(level.available()).append('\n');
            if (level.available() < 3) {
                low.add(level.sku());
            }
        }
        return report.append("niski stan: ").append(String.join(", ", low)).append('\n').toString();
    }
}
