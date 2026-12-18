package pl.training.workshop.m9.s03_packages_to_modules.start.repository;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.m9.s03_packages_to_modules.start.model.Order;

/** Tabela zamówień w pamięci. */
public class OrderRepository {
    private final Map<String, Order> orders = new LinkedHashMap<>();

    public String nextId() {
        return "ZAM-" + (orders.size() + 1);
    }

    public void save(Order order) {
        orders.put(order.getId(), order);
    }

    public Order find(String id) {
        return orders.get(id);
    }
}
