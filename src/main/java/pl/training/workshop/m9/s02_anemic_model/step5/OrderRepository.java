package pl.training.workshop.m9.s02_anemic_model.step5;

import java.util.LinkedHashMap;
import java.util.Map;

/** Złożone zamówienia. */
public class OrderRepository {
    private final Map<String, Order> submitted = new LinkedHashMap<>();

    public void save(Order order) {
        submitted.put(order.getId(), order);
    }

    public int count() {
        return submitted.size();
    }
}
