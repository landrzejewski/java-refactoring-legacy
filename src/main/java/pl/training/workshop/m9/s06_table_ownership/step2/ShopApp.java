package pl.training.workshop.m9.s06_table_ownership.step2;

import java.math.BigDecimal;

import pl.training.workshop.m9.s06_table_ownership.ShopOperations;
import pl.training.workshop.m9.s06_table_ownership.step2.loyalty.LoyaltyService;
import pl.training.workshop.m9.s06_table_ownership.step2.orders.OrderService;
import pl.training.workshop.m9.s06_table_ownership.step2.reports.ReportService;

/**
 * Krok 2: tabele zapisuje i czyta tylko ich właściciel; raport składa dane z modeli opublikowanych.
 * Punkt wejścia używany przez testy - nie zmieniaj konstruktora ani sygnatur metod kontraktu.
 */
public class ShopApp implements ShopOperations {
    private final Database db = new Database();
    private final LoyaltyService loyalty = new LoyaltyService(db);
    private final OrderService orders = new OrderService(db, loyalty);
    private final ReportService reports = new ReportService(orders, loyalty);

    public ShopApp() {
        loyalty.useOrders(orders); // cykl orders <-> loyalty widoczny także przy składaniu aplikacji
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
