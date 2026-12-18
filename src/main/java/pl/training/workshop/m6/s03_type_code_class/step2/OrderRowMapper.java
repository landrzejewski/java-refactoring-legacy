package pl.training.workshop.m6.s03_type_code_class.step2;

import java.util.HashMap;
import java.util.Map;

/** Odczyt i zapis zamówienia w tabeli. Kolumna {@code status} przechowuje liczbę. */
public class OrderRowMapper {
    public Order fromRow(Map<String, Object> row) {
        return new Order((String) row.get("id"), (Integer) row.get("status"));
    }

    public Map<String, Object> toRow(Order order) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", order.getId());
        row.put("status", order.getStatus());
        return row;
    }
}
