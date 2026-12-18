package pl.training.workshop.m6.s08_observer.step3;

import java.util.List;

import pl.training.workshop.m6.s08_observer.LoyaltyProgram;
import pl.training.workshop.m6.s08_observer.Order;
import pl.training.workshop.m6.s08_observer.OrderCompletion;
import pl.training.workshop.m6.s08_observer.OrderRepository;

/**
 * Krok 3: magazyn też słucha zdarzenia ({@link WarehouseReleaseListener}). Rejestrujemy go za pocztą, czyli
 * w dotychczasowej kolejności wywołań.
 */
public class OrderCompletionService implements OrderCompletion {
    private final OrderRepository repository;
    private final LoyaltyProgram loyalty;
    private final List<OrderCompletedListener> listeners;

    public OrderCompletionService(OrderRepository repository, LoyaltyProgram loyalty,
                                  List<OrderCompletedListener> listeners) {
        this.repository = repository;
        this.loyalty = loyalty;
        this.listeners = List.copyOf(listeners);
    }

    @Override
    public void complete(Order order) {
        order.markCompleted();
        repository.save(order);
        var event = new OrderCompleted(order.id(), order.customerId(), order.customerEmail(),
                order.reservationId(), order.total());
        listeners.forEach(listener -> listener.onCompleted(event));
        loyalty.addPoints(order.customerId(), order.total());
    }
}
