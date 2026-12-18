package pl.training.exercises.m8.ex04_orders_loyalty_adr.start.orders;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m8.ex04_orders_loyalty_adr.start.loyalty.PointsLedger;
import pl.training.exercises.m8.ex04_orders_loyalty_adr.start.loyalty.PointsPolicy;

/**
 * Zamówienia. Sięgają do wnętrza lojalności (księga i reguła naliczania): zespół Lojalność nie może zmienić
 * swojej reguły ani księgi bez zmiany zamówień.
 */
public class OrderService {
    private final List<String> orders = new ArrayList<>();
    private final PointsLedger ledger;
    private final PointsPolicy policy;

    public OrderService(PointsLedger ledger, PointsPolicy policy) {
        this.ledger = ledger;
        this.policy = policy;
    }

    public void placeOrder(String customerId, BigDecimal total) {
        orders.add(customerId + " " + total);
        ledger.add(customerId, policy.pointsFor(total));
    }
}
