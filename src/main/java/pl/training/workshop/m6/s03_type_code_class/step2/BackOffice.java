package pl.training.workshop.m6.s03_type_code_class.step2;

import java.util.List;
import java.util.Map;

import pl.training.workshop.m6.s03_type_code_class.OrderRecords;

/** Punkt wejścia testów: zaplecze sklepu. Nie zmieniaj sygnatury konstruktora. */
public class BackOffice implements OrderRecords {
    private final OrderRowMapper mapper = new OrderRowMapper();
    private final OrderCsvExport export = new OrderCsvExport();
    private final PaymentService payments = new PaymentService();

    public BackOffice() {
    }

    @Override
    public String exportCsv(List<Map<String, Object>> rows) {
        return export.export(rows.stream().map(mapper::fromRow).toList());
    }

    @Override
    public Map<String, Object> markPaid(Map<String, Object> row) {
        Order order = mapper.fromRow(row);
        payments.markPaid(order);
        return mapper.toRow(order);
    }
}
