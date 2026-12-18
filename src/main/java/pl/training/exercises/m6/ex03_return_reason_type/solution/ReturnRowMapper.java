package pl.training.exercises.m6.ex03_return_reason_type.solution;

import java.util.HashMap;
import java.util.Map;

/** Granica z bazą: kod tłumaczymy na typ przy odczycie, a przy zapisie z powrotem na jawny kod. */
public class ReturnRowMapper {
    public ReturnItem fromRow(Map<String, Object> row) {
        return new ReturnItem((String) row.get("id"), ReturnReason.fromCode((String) row.get("reason")));
    }

    public Map<String, Object> toRow(ReturnItem item) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", item.getId());
        row.put("reason", item.reason().code());
        return row;
    }
}
