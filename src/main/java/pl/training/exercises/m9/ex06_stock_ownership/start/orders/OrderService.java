package pl.training.exercises.m9.ex06_stock_ownership.start.orders;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m9.ex06_stock_ownership.start.Database;

/** Zamówienia: same sprawdzają i zmniejszają stan w tabeli {@code stock}. */
public class OrderService {
    private final Database db;
    private int sequence;

    public OrderService(Database db) {
        this.db = db;
    }

    public String placeOrder(LinkedHashMap<String, Integer> lines) {
        Map<String, Map<String, Object>> stock = db.table("stock");
        // najpierw sprawdzenie wszystkich pozycji, potem zmiana stanu
        for (Map.Entry<String, Integer> line : lines.entrySet()) {
            Map<String, Object> row = stock.get(line.getKey());
            if (row == null) {
                throw new IllegalArgumentException("unknown product " + line.getKey());
            }
            if ((int) row.get("on_hand") < line.getValue()) {
                throw new IllegalStateException("out of stock " + line.getKey());
            }
        }
        for (Map.Entry<String, Integer> line : lines.entrySet()) {
            Map<String, Object> row = stock.get(line.getKey());
            row.put("on_hand", (int) row.get("on_hand") - line.getValue());
        }
        String id = "O-" + (++sequence);
        Map<String, Object> order = new HashMap<>();
        order.put("id", id);
        order.put("lines", Map.copyOf(lines));
        db.table("orders").put(id, order);
        return id;
    }
}
