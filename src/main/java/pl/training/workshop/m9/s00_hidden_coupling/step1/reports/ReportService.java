package pl.training.workshop.m9.s00_hidden_coupling.step1.reports;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import pl.training.workshop.m9.s00_hidden_coupling.Database;
import pl.training.workshop.m9.s00_hidden_coupling.step1.catalog.CatalogService;
import pl.training.workshop.m9.s00_hidden_coupling.step1.catalog.Product;

/**
 * Raport dnia. Czyta surowe kolumny tabeli {@code orders} i zna kody statusów ({@code N}, {@code P}),
 * choć nie importuje ani zamówień, ani płatności.
 */
public class ReportService {
    private final Database db;
    private final CatalogService catalog;

    public ReportService(Database db, CatalogService catalog) {
        this.db = db;
        this.catalog = catalog;
    }

    public String dailyReport() {
        StringBuilder out = new StringBuilder();
        int paidCount = 0;
        BigDecimal paidTotal = BigDecimal.ZERO;
        BigDecimal vat = BigDecimal.ZERO;
        for (Map<String, Object> row : db.selectAll("orders")) {
            String status = (String) row.get("status");
            String label;
            if ("N".equals(status)) {
                label = "NEW";
            } else if ("P".equals(status)) {
                label = "PAID";
            } else {
                label = "?" + status;
            }
            BigDecimal total = (BigDecimal) row.get("total");
            out.append(row.get("id")).append(';').append(row.get("customer_id")).append(';')
                    .append(label).append(';').append(total).append('\n');
            if ("P".equals(status)) {
                paidCount++;
                paidTotal = paidTotal.add(total);
                Product product = catalog.find((String) row.get("sku"));
                vat = vat.add(total.multiply(product.getTaxRate()).setScale(2, RoundingMode.HALF_UP));
            }
        }
        out.append("paid orders: ").append(paidCount).append(", total: ").append(paidTotal)
                .append(", vat: ").append(vat).append('\n');
        return out.toString();
    }
}
