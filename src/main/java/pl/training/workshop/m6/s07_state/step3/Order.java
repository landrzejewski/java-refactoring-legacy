package pl.training.workshop.m6.s07_state.step3;

import java.math.BigDecimal;

import pl.training.workshop.m6.s07_state.OrderOperations;
import pl.training.workshop.m6.s07_state.OrderStatus;
import pl.training.workshop.m6.s07_state.Payments;

/**
 * Krok 3: {@code ship} przeniesione do stanów. {@code PAID} nadpisuje {@code ship}, pozostałe stany
 * dziedziczą domyślny błąd z tym samym komunikatem co w start.
 */
public class Order implements OrderOperations {
    private final String id;
    private final BigDecimal total;
    private final Payments payments;
    private OrderState state = OrderState.NEW;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Order(String id, BigDecimal total, Payments payments) {
        this.id = id;
        this.total = total;
        this.payments = payments;
    }

    @Override
    public void pay() {
        state = state.pay(this);
    }

    @Override
    public void ship() {
        state = state.ship(this);
    }

    @Override
    public void cancel() {
        if (state == OrderState.NEW) {
            state = OrderState.CANCELLED;
        } else if (state == OrderState.PAID) {
            refund();
            state = OrderState.CANCELLED;
        } else {
            throw new IllegalStateException("cannot cancel order in state " + state);
        }
    }

    @Override
    public OrderStatus status() {
        return state.status();
    }

    // Operacje, których stany potrzebują od kontekstu. Pakietowe: widzą je stany, nie klienci zamówienia.
    void charge() {
        payments.charge(id, total);
    }

    void refund() {
        payments.refund(id);
    }
}
