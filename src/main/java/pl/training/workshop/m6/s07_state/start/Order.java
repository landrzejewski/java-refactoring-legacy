package pl.training.workshop.m6.s07_state.start;

import java.math.BigDecimal;

import pl.training.workshop.m6.s07_state.OrderOperations;
import pl.training.workshop.m6.s07_state.OrderStatus;
import pl.training.workshop.m6.s07_state.Payments;

/**
 * Start: każda operacja sprawdza etap zamówienia warunkami i sama ustawia następny.
 *
 * <p>Reguły przejść NEW -&gt; PAID -&gt; SHIPPED i NEW/PAID -&gt; CANCELLED są rozsiane po trzech metodach.
 * Żeby odpowiedzieć na pytanie „co wolno zrobić z opłaconym zamówieniem?”, trzeba przeczytać całą klasę.
 * Nowy etap (np. „wstrzymane”) oznacza zmianę każdej operacji.
 */
public class Order implements OrderOperations {
    private final String id;
    private final BigDecimal total;
    private final Payments payments;
    private OrderStatus status = OrderStatus.NEW;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Order(String id, BigDecimal total, Payments payments) {
        this.id = id;
        this.total = total;
        this.payments = payments;
    }

    @Override
    public void pay() {
        if (status == OrderStatus.NEW) {
            payments.charge(id, total);
            status = OrderStatus.PAID;
        } else {
            throw new IllegalStateException("cannot pay order in state " + status);
        }
    }

    @Override
    public void ship() {
        if (status == OrderStatus.PAID) {
            status = OrderStatus.SHIPPED;
        } else {
            throw new IllegalStateException("cannot ship order in state " + status);
        }
    }

    @Override
    public void cancel() {
        if (status == OrderStatus.NEW) {
            status = OrderStatus.CANCELLED;
        } else if (status == OrderStatus.PAID) {
            payments.refund(id);
            status = OrderStatus.CANCELLED;
        } else {
            throw new IllegalStateException("cannot cancel order in state " + status);
        }
    }

    @Override
    public OrderStatus status() {
        return status;
    }
}
