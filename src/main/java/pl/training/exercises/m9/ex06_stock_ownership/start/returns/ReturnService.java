package pl.training.exercises.m9.ex06_stock_ownership.start.returns;

import java.util.Map;

import pl.training.exercises.m9.ex06_stock_ownership.start.Database;

/** Zwroty: same zwiększają stan w tabeli {@code stock}, jeśli towar nadaje się do sprzedaży. */
public class ReturnService {
    private final Database db;

    public ReturnService(Database db) {
        this.db = db;
    }

    public void accept(String sku, int quantity, boolean damaged) {
        Map<String, Object> row = db.table("stock").get(sku);
        if (row == null) {
            throw new IllegalArgumentException("unknown product " + sku);
        }
        if (!damaged) {
            row.put("on_hand", (int) row.get("on_hand") + quantity);
        }
    }
}
