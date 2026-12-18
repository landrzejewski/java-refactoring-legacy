package pl.training.exercises.m9.ex06_stock_ownership.solution.orders;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m9.ex06_stock_ownership.solution.Database;
import pl.training.exercises.m9.ex06_stock_ownership.solution.inventory.Inventory;

/** Zamówienia: rezerwację całego zamówienia zlecają magazynowi i nie znają jego tabeli. */
public class OrderService {
    private final Database db;
    private final Inventory inventory;
    private int sequence;

    public OrderService(Database db, Inventory inventory) {
        this.db = db;
        this.inventory = inventory;
    }

    public String placeOrder(LinkedHashMap<String, Integer> lines) {
        inventory.reserve(lines);
        String id = "O-" + (++sequence);
        Map<String, Object> order = new HashMap<>();
        order.put("id", id);
        order.put("lines", Map.copyOf(lines));
        db.table("orders").put(id, order);
        return id;
    }
}
