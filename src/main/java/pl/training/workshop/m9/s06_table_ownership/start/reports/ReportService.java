package pl.training.workshop.m9.s06_table_ownership.start.reports;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m9.s06_table_ownership.start.Database;

/**
 * Raport zna nazwy kolumn i kody statusów zamówień oraz łączy tabelę zamówień z tabelą punktów (JOIN).
 * Analiza importów nie widzi tej zależności: raport nie importuje niczego z modułów orders i loyalty.
 */
public class ReportService {
    private final Database db;

    public ReportService(Database db) {
        this.db = db;
    }

    public String salesReport() {
        StringBuilder report = new StringBuilder("RAPORT SPRZEDAŻY\n");
        BigDecimal paid = BigDecimal.ZERO;
        for (Map<String, Object> order : db.table("orders").values()) {
            String code = (String) order.get("status");
            String status = switch (code) {
                case "N" -> "NEW";
                case "P" -> "PAID";
                case "L" -> "PAID_WITH_POINTS";
                default -> "UNKNOWN";
            };
            if (!code.equals("N")) {
                paid = paid.add((BigDecimal) order.get("total"));
            }
            Map<String, Object> points = db.table("loyalty_points").get(order.get("customer_id"));
            int balance = points == null ? 0 : (int) points.get("balance");
            report.append(order.get("id")).append(';').append(order.get("customer_id")).append(';')
                    .append(status).append(';').append(order.get("total")).append(";punkty klienta=")
                    .append(balance).append('\n');
        }
        return report.append("opłacone razem: ").append(paid).append('\n').toString();
    }
}
