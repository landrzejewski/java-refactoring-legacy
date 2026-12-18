package pl.training.workshop.m9.s03_packages_to_modules.step4.orders;

import java.util.LinkedHashMap;
import java.util.Map;


/** Tabela zamówień w pamięci. */
class OrderRepository {
    private final Map<String, Order> orders = new LinkedHashMap<>();

    String nextId() {
        return "ZAM-" + (orders.size() + 1);
    }

    void save(Order order) {
        orders.put(order.getId(), order);
    }

    Order find(String id) {
        return orders.get(id);
    }
}
