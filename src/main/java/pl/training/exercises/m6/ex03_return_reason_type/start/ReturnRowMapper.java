package pl.training.exercises.m6.ex03_return_reason_type.start;

import java.util.HashMap;
import java.util.Map;

/** Odczyt i zapis zwrotu w tabeli. Kolumna {@code reason} przechowuje trzyliterowy kod. */
public class ReturnRowMapper {
    public ReturnItem fromRow(Map<String, Object> row) {
        return new ReturnItem((String) row.get("id"), (String) row.get("reason"));
    }

    public Map<String, Object> toRow(ReturnItem item) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", item.getId());
        row.put("reason", item.getReason());
        return row;
    }
}
