package pl.training.exercises.m8.ex04_orders_loyalty_adr.solution;

import java.math.BigDecimal;

import pl.training.exercises.m8.ex04_orders_loyalty_adr.Shop;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.loyalty.LoyaltyApi;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.loyalty.LoyaltyService;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.loyalty.PointsLedger;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.loyalty.PointsPolicy;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.orders.OrderService;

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
        LoyaltyApi loyalty = new LoyaltyService(new PointsLedger(), new PointsPolicy());
        return new ShopModules(new OrderService(loyalty), loyalty);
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
