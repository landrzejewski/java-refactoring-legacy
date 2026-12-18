package pl.training.workshop.m6.s08_observer.start;

import pl.training.workshop.m6.s08_observer.LoyaltyProgram;
import pl.training.workshop.m6.s08_observer.Mailer;
import pl.training.workshop.m6.s08_observer.Order;
import pl.training.workshop.m6.s08_observer.OrderCompletion;
import pl.training.workshop.m6.s08_observer.OrderRepository;
import pl.training.workshop.m6.s08_observer.Warehouse;

/**
 * Start: realizacja zamówienia sama powiadamia pocztę, magazyn i program lojalnościowy (slajd 6.8,
 * powiadomienia zapisane na sztywno). Klasa zależy od trzech modułów, które nie należą do jej
 * odpowiedzialności, a każdy nowy odbiorca to zmiana tej klasy.
 */
public class OrderCompletionService implements OrderCompletion {
    private final OrderRepository repository;
    private final Mailer mailer;
    private final Warehouse warehouse;
    private final LoyaltyProgram loyalty;

    public OrderCompletionService(OrderRepository repository, Mailer mailer, Warehouse warehouse,
                                  LoyaltyProgram loyalty) {
        this.repository = repository;
        this.mailer = mailer;
        this.warehouse = warehouse;
        this.loyalty = loyalty;
    }

    @Override
    public void complete(Order order) {
        order.markCompleted();
        repository.save(order);
        mailer.send(order.customerEmail(), "Zamówienie " + order.id() + " zrealizowane");
        warehouse.release(order.reservationId());
        loyalty.addPoints(order.customerId(), order.total());
    }
}
