package pl.training.workshop.m9.s01_boundaries.step1;

import java.math.BigDecimal;

import pl.training.workshop.m9.s01_boundaries.OrderStatus;
import pl.training.workshop.m9.s01_boundaries.Shop;
import pl.training.workshop.m9.s01_boundaries.step1.loyalty.PointsLedger;
import pl.training.workshop.m9.s01_boundaries.step1.orders.OrderService;

/** Składa sklep z modułów. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class ShopApp implements Shop {
    private final PointsLedger ledger = new PointsLedger();
    private final OrderService orders = new OrderService(ledger);

    @Override
    public String placeOrder(String customerId, BigDecimal total) {
        return orders.placeOrder(customerId, total);
    }

    @Override
    public void markPaid(String orderId) {
        orders.markPaid(orderId);
    }

    @Override
    public OrderStatus statusOf(String orderId) {
        return orders.find(orderId).status();
    }

    @Override
    public int pointsOf(String customerId) {
        return ledger.balanceOf(customerId);
    }
}
