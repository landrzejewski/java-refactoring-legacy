package pl.training.exercises.m9.ex06_stock_ownership.solution.inventory;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m9.ex06_stock_ownership.solution.Database;

/**
 * Wejście modułu magazynu - jedynego właściciela tabeli {@code stock}. Udostępnia operacje dziedzinowe
 * ({@link #reserve}, {@link #restock}) i model opublikowany ({@link StockLevel}), a nie {@code find/save/update}.
 */
public class Inventory {
    private final Database db;

    public Inventory(Database db) {
        this.db = db;
    }

    public void register(String sku, String name, int onHand) {
        Map<String, Object> row = new HashMap<>();
        row.put("sku", sku);
        row.put("name", name);
        row.put("on_hand", onHand);
        stock().put(sku, row);
    }

    /** Rezerwuje wszystkie pozycje albo żadną: najpierw sprawdzenie całości, potem zmiana stanu. */
    public void reserve(LinkedHashMap<String, Integer> lines) {
        for (Map.Entry<String, Integer> line : lines.entrySet()) {
            if ((int) row(line.getKey()).get("on_hand") < line.getValue()) {
                throw new IllegalStateException("out of stock " + line.getKey());
            }
        }
        lines.forEach((sku, quantity) -> change(sku, -quantity));
    }

    public void restock(String sku, int quantity) {
        change(sku, quantity);
    }

    public StockLevel levelOf(String sku) {
        return toLevel(row(sku));
    }

    public List<StockLevel> levels() {
        return stock().values().stream().map(Inventory::toLevel).toList();
    }

    private void change(String sku, int delta) {
        Map<String, Object> row = row(sku);
        row.put("on_hand", (int) row.get("on_hand") + delta);
    }

    private Map<String, Object> row(String sku) {
        Map<String, Object> row = stock().get(sku);
        if (row == null) {
            throw new IllegalArgumentException("unknown product " + sku);
        }
        return row;
    }

    private Map<String, Map<String, Object>> stock() {
        return db.table("stock");
    }

    private static StockLevel toLevel(Map<String, Object> row) {
        return new StockLevel((String) row.get("sku"), (String) row.get("name"), (int) row.get("on_hand"));
    }
}
