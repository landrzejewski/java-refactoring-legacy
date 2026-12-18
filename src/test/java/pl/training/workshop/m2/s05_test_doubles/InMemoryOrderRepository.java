package pl.training.workshop.m2.s05_test_doubles;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.support.EventLog;

/**
 * Fake (imitacja): działa naprawdę, ale w pamięci. Test sprawdza przez niego STAN - czy zamówienie zostało
 * zapisane i z jaką kwotą. Zgodność z {@link FileOrderRepository} potwierdza {@code OrderRepositoryContract}.
 */
final class InMemoryOrderRepository implements OrderRepository {
    private final Map<OrderId, Order> orders = new LinkedHashMap<>();
    private final EventLog log;

    InMemoryOrderRepository() {
        this(new EventLog());
    }

    InMemoryOrderRepository(EventLog log) {
        this.log = log;
    }

    @Override
    public OrderId nextId() {
        return new OrderId("ZAM-" + (orders.size() + 1));
    }

    @Override
    public void save(Order order) {
        if (orders.containsKey(order.id())) {
            throw new DuplicateOrderException(order.id());
        }
        orders.put(order.id(), order);
        log.record("save " + order.id().value());
    }

    @Override
    public Order find(OrderId id) {
        return orders.get(id);
    }

    int size() {
        return orders.size();
    }
}
