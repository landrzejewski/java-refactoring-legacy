package pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.orders;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.loyalty.LoyaltyApi;

/** Zamówienia korzystają wyłącznie z opublikowanego interfejsu lojalności (ADR-0001). */
public class OrderService {
    private final List<String> orders = new ArrayList<>();
    private final LoyaltyApi loyalty;

    public OrderService(LoyaltyApi loyalty) {
        this.loyalty = loyalty;
    }

    public void placeOrder(String customerId, BigDecimal total) {
        orders.add(customerId + " " + total);
        loyalty.recordPurchase(customerId, total);
    }
}
