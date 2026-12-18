package pl.training.exercises.m9.ex06_stock_ownership.start.reports;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m9.ex06_stock_ownership.start.Database;

/** Raport stanów: zna nazwy kolumn tabeli {@code stock}. */
public class StockReport {
    private final Database db;

    public StockReport(Database db) {
        this.db = db;
    }

    public String render() {
        StringBuilder report = new StringBuilder("STAN MAGAZYNU\n");
        List<String> low = new ArrayList<>();
        for (Map<String, Object> row : db.table("stock").values()) {
            int onHand = (int) row.get("on_hand");
            report.append(row.get("sku")).append(';').append(row.get("name")).append(';').append(onHand).append('\n');
            if (onHand < 3) {
                low.add((String) row.get("sku"));
            }
        }
        return report.append("niski stan: ").append(String.join(", ", low)).append('\n').toString();
    }
}
