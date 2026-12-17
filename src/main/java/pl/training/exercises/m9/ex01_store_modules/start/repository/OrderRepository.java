package pl.training.exercises.m9.ex01_store_modules.start.repository;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m9.ex01_store_modules.start.model.Order;

public class OrderRepository {

    private final Map<String, Order> orders = new LinkedHashMap<>();

    public String nextId() {
        return "Z" + (orders.size() + 1);
    }

    public void save(Order order) {
        orders.put(order.getId(), order);
    }

    public Order findById(String id) {
        return orders.get(id);
    }
}
