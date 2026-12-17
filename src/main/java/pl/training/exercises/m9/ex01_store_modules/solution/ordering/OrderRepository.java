package pl.training.exercises.m9.ex01_store_modules.solution.ordering;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

final class OrderRepository {

    private final Map<String, Order> orders = new LinkedHashMap<>();

    String nextId() {
        return "Z" + (orders.size() + 1);
    }

    void save(Order order) {
        orders.put(order.id(), order);
    }

    Optional<Order> find(String id) {
        return Optional.ofNullable(orders.get(id));
    }
}
