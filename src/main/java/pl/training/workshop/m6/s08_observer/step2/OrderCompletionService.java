package pl.training.workshop.m6.s08_observer.step2;

import java.util.List;

import pl.training.workshop.m6.s08_observer.LoyaltyProgram;
import pl.training.workshop.m6.s08_observer.Order;
import pl.training.workshop.m6.s08_observer.OrderCompletion;
import pl.training.workshop.m6.s08_observer.OrderRepository;
import pl.training.workshop.m6.s08_observer.Warehouse;

/**
 * Krok 2: mail do klienta wysyła obserwator {@link CustomerMailListener}, zarejestrowany w korzeniu kompozycji.
 * Wywołanie poczty i pole {@code mailer} zniknęły z podmiotu.
 */
public class OrderCompletionService implements OrderCompletion {
    private final OrderRepository repository;
    private final Warehouse warehouse;
    private final LoyaltyProgram loyalty;
    private final List<OrderCompletedListener> listeners;

    public OrderCompletionService(OrderRepository repository, Warehouse warehouse, LoyaltyProgram loyalty,
                                  List<OrderCompletedListener> listeners) {
        this.repository = repository;
        this.warehouse = warehouse;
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
        warehouse.release(order.reservationId());
        loyalty.addPoints(order.customerId(), order.total());
    }
}
