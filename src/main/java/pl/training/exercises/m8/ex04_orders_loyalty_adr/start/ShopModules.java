package pl.training.exercises.m8.ex04_orders_loyalty_adr.start;

import java.math.BigDecimal;

import pl.training.exercises.m8.ex04_orders_loyalty_adr.Shop;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.start.loyalty.LoyaltyApi;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.start.loyalty.LoyaltyService;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.start.loyalty.PointsLedger;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.start.loyalty.PointsPolicy;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.start.orders.OrderService;

/** Składanie modułów (korzeń wariantu). */
public final class ShopModules implements Shop {
    private final OrderService orders;
    private final LoyaltyApi loyalty;

    private ShopModules(OrderService orders, LoyaltyApi loyalty) {
        this.orders = orders;
        this.loyalty = loyalty;
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static Shop create() {
        PointsLedger ledger = new PointsLedger();
        PointsPolicy policy = new PointsPolicy();
        return new ShopModules(new OrderService(ledger, policy), new LoyaltyService(ledger, policy));
    }

    @Override
    public void placeOrder(String customerId, BigDecimal total) {
        orders.placeOrder(customerId, total);
    }

    @Override
    public int points(String customerId) {
        return loyalty.balance(customerId);
    }
}
