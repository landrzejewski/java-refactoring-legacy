package pl.training.workshop.m9.s04_layers.step4.orders.infrastructure;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s04_layers.step4.orders.domain.Order;
import pl.training.workshop.m9.s04_layers.step4.orders.domain.OrderRepository;

/** Dawne {@code SqlOrderDao}: ten sam format wierszy tabeli {@code orders}, teraz za interfejsem dziedziny. */
public class InMemoryOrderRepository implements OrderRepository {
    private final List<String> rows = new ArrayList<>();

    @Override
    public String nextId() {
        return "ZAM-" + (rows.size() + 1);
    }

    @Override
    public void save(Order order) {
        rows.add(order.id() + ";" + order.customerId() + ";" + order.total());
    }

    public List<String> rows() {
        return List.copyOf(rows);
    }
}
