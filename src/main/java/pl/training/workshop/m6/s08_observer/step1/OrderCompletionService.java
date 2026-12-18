package pl.training.workshop.m6.s08_observer.step1;

import java.util.List;

import pl.training.workshop.m6.s08_observer.LoyaltyProgram;
import pl.training.workshop.m6.s08_observer.Mailer;
import pl.training.workshop.m6.s08_observer.Order;
import pl.training.workshop.m6.s08_observer.OrderCompletion;
import pl.training.workshop.m6.s08_observer.OrderRepository;
import pl.training.workshop.m6.s08_observer.Warehouse;

/**
 * Krok 1: podmiot (Subject) ma listę obserwatorów z konstruktora i publikuje zdarzenie, ale lista jest jeszcze
 * pusta, a wszystkie wywołania zostały.
 *
 * <p>Obserwatorów powiadamiamy zaraz po zapisie, przed starymi wywołaniami. Kolejni odbiorcy przenoszeni do
 * listy (najpierw poczta) zachowają więc dotychczasową kolejność skutków.
 */
public class OrderCompletionService implements OrderCompletion {
    private final OrderRepository repository;
    private final Mailer mailer;
    private final Warehouse warehouse;
    private final LoyaltyProgram loyalty;
    private final List<OrderCompletedListener> listeners;

    public OrderCompletionService(OrderRepository repository, Mailer mailer, Warehouse warehouse,
                                  LoyaltyProgram loyalty, List<OrderCompletedListener> listeners) {
        this.repository = repository;
        this.mailer = mailer;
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
        mailer.send(order.customerEmail(), "Zamówienie " + order.id() + " zrealizowane");
        warehouse.release(order.reservationId());
        loyalty.addPoints(order.customerId(), order.total());
    }
}
