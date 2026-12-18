package pl.training.workshop.m6.s03_type_code_class.step4;

import java.util.HashMap;
import java.util.Map;

/**
 * Odczyt i zapis zamówienia w tabeli. Granica systemu: kod tłumaczymy na typ raz, przy odczycie, i z powrotem
 * na jawny kod przy zapisie (slajd „Trwały zapis kodu…”).
 */
public class OrderRowMapper {
    public Order fromRow(Map<String, Object> row) {
        return new Order((String) row.get("id"), OrderStatus.fromCode((Integer) row.get("status")));
    }

    public Map<String, Object> toRow(Order order) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", order.getId());
        row.put("status", order.status().code());
        return row;
    }
}
