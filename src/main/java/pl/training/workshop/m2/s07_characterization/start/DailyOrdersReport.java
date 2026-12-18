package pl.training.workshop.m2.s07_characterization.start;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m2.s07_characterization.DailyReport;
import pl.training.workshop.m2.s07_characterization.Item;
import pl.training.workshop.m2.s07_characterization.OrderRecord;

/**
 * Start: raport dzienny. Wynik zależy od trzech rzeczy spoza danych wejściowych (slajd 2.7, „Powtarzalność
 * testu”): chwili uruchomienia ({@code LocalDateTime.now()}), ustawień regionalnych ({@code %.2f} bez
 * {@code Locale}) i kolejności elementów {@link HashMap}.
 */
public class DailyOrdersReport implements DailyReport {
    private final List<OrderRecord> orders;
    private final LegacyPricing pricing = new LegacyPricing();

    /** Punkt wejścia używany przez testy i przez stary kod - nie zmieniaj sygnatury. */
    public DailyOrdersReport(List<OrderRecord> orders) {
        this.orders = orders;
    }

    @Override
    public String render() {
        String header = "Raport dzienny\nData: " + LocalDateTime.now() + "\n";
        Map<String, BigDecimal> perCustomer = new HashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (OrderRecord o : orders) {
            BigDecimal value = pricing.total(o.items().toArray(new Item[0]));
            perCustomer.merge(o.customer(), value, BigDecimal::add);
            total = total.add(value);
        }
        StringBuilder sb = new StringBuilder(header);
        for (Map.Entry<String, BigDecimal> e : perCustomer.entrySet()) {
            sb.append(e.getKey()).append(": ").append(String.format("%.2f", e.getValue())).append("\n");
        }
        sb.append("Suma: ").append(String.format("%.2f", total)).append("\n");
        sb.append("Zamowien: ").append(orders.size()).append("\n");
        return sb.toString();
    }
}
