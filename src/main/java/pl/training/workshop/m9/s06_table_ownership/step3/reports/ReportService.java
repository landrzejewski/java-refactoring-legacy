package pl.training.workshop.m9.s06_table_ownership.step3.reports;

import java.math.BigDecimal;

import pl.training.workshop.m9.s06_table_ownership.step3.loyalty.LoyaltyService;
import pl.training.workshop.m9.s06_table_ownership.step3.orders.OrderStatus;
import pl.training.workshop.m9.s06_table_ownership.step3.orders.OrderSummary;
import pl.training.workshop.m9.s06_table_ownership.step3.orders.OrderService;

/**
 * Krok 2: raport czyta rekordy opublikowane przez właścicieli danych i łączy je w kodzie zamiast JOIN-a.
 * Nie zna kolumn ani kodów statusów - zmiana tabeli {@code orders} go nie dotyczy.
 */
public class ReportService {
    private final OrderService orders;
    private final LoyaltyService loyalty;

    public ReportService(OrderService orders, LoyaltyService loyalty) {
        this.orders = orders;
        this.loyalty = loyalty;
    }

    public String salesReport() {
        StringBuilder report = new StringBuilder("RAPORT SPRZEDAŻY\n");
        BigDecimal paid = BigDecimal.ZERO;
        for (OrderSummary order : orders.summaries()) {
            if (order.status() != OrderStatus.NEW) {
                paid = paid.add(order.total());
            }
            report.append(order.orderId()).append(';').append(order.customerId()).append(';')
                    .append(order.status()).append(';').append(order.total()).append(";punkty klienta=")
                    .append(loyalty.balanceOf(order.customerId())).append('\n');
        }
        return report.append("opłacone razem: ").append(paid).append('\n').toString();
    }
}
