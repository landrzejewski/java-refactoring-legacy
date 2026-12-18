package pl.training.workshop.m9.s06_table_ownership.start;

import java.math.BigDecimal;

import pl.training.workshop.m9.s06_table_ownership.ShopOperations;
import pl.training.workshop.m9.s06_table_ownership.start.loyalty.LoyaltyService;
import pl.training.workshop.m9.s06_table_ownership.start.orders.OrderService;
import pl.training.workshop.m9.s06_table_ownership.start.reports.ReportService;

/**
 * Start: trzy moduły bez wspólnych importów, za to ze wspólnymi tabelami.
 * Punkt wejścia używany przez testy - nie zmieniaj konstruktora ani sygnatur metod kontraktu.
 */
public class ShopApp implements ShopOperations {
    private final Database db = new Database();
    private final OrderService orders = new OrderService(db);
    private final LoyaltyService loyalty = new LoyaltyService(db);
    private final ReportService reports = new ReportService(db);

    public ShopApp() {
    }

    @Override
    public String placeOrder(String customerId, BigDecimal total) {
        return orders.placeOrder(customerId, total);
    }

    @Override
    public void payByCard(String orderId) {
        orders.payByCard(orderId);
    }

    @Override
    public void payWithPoints(String orderId) {
        loyalty.payWithPoints(orderId);
    }

    @Override
    public void grantPoints(String customerId, int points) {
        loyalty.grant(customerId, points);
    }

    @Override
    public int pointsOf(String customerId) {
        return loyalty.balanceOf(customerId);
    }

    @Override
    public String salesReport() {
        return reports.salesReport();
    }
}
