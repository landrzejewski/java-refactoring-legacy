package pl.training.exercises.m8.ex04_orders_loyalty_adr.solution.loyalty;

import java.util.HashMap;
import java.util.Map;

/** Wnętrze modułu lojalności: księga punktów. */
public class PointsLedger {
    private final Map<String, Integer> balances = new HashMap<>();

    public void add(String customerId, int points) {
        balances.merge(customerId, points, Integer::sum);
    }

    public int balance(String customerId) {
        return balances.getOrDefault(customerId, 0);
    }
}
