package pl.training.workshop.m2.s04_test_pyramid;

import java.util.ArrayList;
import java.util.List;

/** Fake repozytorium w pamięci dla testów komponentu. Nie ma kolumn ani pliku - formatu nie sprawdzi. */
final class InMemoryOrderRepository implements OrderRepository {
    private final List<PlacedOrder> orders = new ArrayList<>();

    @Override
    public void save(PlacedOrder order) {
        orders.add(order);
    }

    @Override
    public List<PlacedOrder> findAll() {
        return List.copyOf(orders);
    }
}
