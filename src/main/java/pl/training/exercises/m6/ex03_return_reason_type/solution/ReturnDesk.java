package pl.training.exercises.m6.ex03_return_reason_type.solution;

import java.util.List;
import java.util.Map;

import pl.training.exercises.m6.ex03_return_reason_type.ReturnRecords;

/** Punkt wejścia testów: dział zwrotów. Nie zmieniaj sygnatury konstruktora. */
public class ReturnDesk implements ReturnRecords {
    private final ReturnRowMapper mapper = new ReturnRowMapper();
    private final ReturnPolicy policy = new ReturnPolicy();
    private final ReturnCsvExport export = new ReturnCsvExport();
    private final InspectionService inspection = new InspectionService();

    public ReturnDesk() {
    }

    @Override
    public boolean shopPaysReturnShipping(Map<String, Object> row) {
        return policy.shopPaysShipping(mapper.fromRow(row));
    }

    @Override
    public String exportCsv(List<Map<String, Object>> rows) {
        return export.export(rows.stream().map(mapper::fromRow).toList());
    }

    @Override
    public Map<String, Object> markDamaged(Map<String, Object> row) {
        ReturnItem item = mapper.fromRow(row);
        inspection.markDamaged(item);
        return mapper.toRow(item);
    }
}
