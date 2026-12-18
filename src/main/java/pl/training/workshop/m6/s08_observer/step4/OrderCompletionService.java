package pl.training.workshop.m6.s08_observer.step4;

import java.util.List;

import pl.training.workshop.m6.s08_observer.Order;
import pl.training.workshop.m6.s08_observer.OrderCompletion;
import pl.training.workshop.m6.s08_observer.OrderRepository;

/**
 * Podmiot (Subject): realizuje zamówienie i publikuje zdarzenie. Krok 4: zna już tylko repozytorium i interfejs
 * obserwatora, który sam definiuje. Kto słucha, decyduje korzeń kompozycji.
 *
 * <p>Semantyka zostaje jak w starym kodzie: obserwatorzy działają w kolejności rejestracji, w tym samym wątku
 * i przed powrotem z metody, a wyjątek jednego przerywa powiadamianie następnych (slajd „Kolejność, błędy
 * i czas życia obserwatorów”).
 */
public class OrderCompletionService implements OrderCompletion {
    private final OrderRepository repository;
    private final List<OrderCompletedListener> listeners;

    public OrderCompletionService(OrderRepository repository, List<OrderCompletedListener> listeners) {
        this.repository = repository;
        this.listeners = List.copyOf(listeners);
    }

    @Override
    public void complete(Order order) {
        order.markCompleted();
        repository.save(order);
        var event = new OrderCompleted(order.id(), order.customerId(), order.customerEmail(),
                order.reservationId(), order.total());
        listeners.forEach(listener -> listener.onCompleted(event));
    }
}
