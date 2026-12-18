package pl.training.workshop.m6.s07_state.step2;

import java.math.BigDecimal;

import pl.training.workshop.m6.s07_state.OrderOperations;
import pl.training.workshop.m6.s07_state.OrderStatus;
import pl.training.workshop.m6.s07_state.Payments;

/**
 * Krok 2: {@code pay} przeniesione do stanów.
 *
 * <p>{@code NEW} nadpisuje {@code pay}: najpierw obciążenie, potem zwrócenie następnego stanu. Kontekst
 * tylko deleguje i zapisuje wynik: {@code state = state.pay(this)}. Gdy bramka zgłosi wyjątek,
 * przypisanie się nie wykona, więc zamówienie zostaje nowe - dokładnie jak w start.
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
        if (state == OrderState.PAID) {
            state = OrderState.SHIPPED;
        } else {
            throw new IllegalStateException("cannot ship order in state " + state);
        }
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
