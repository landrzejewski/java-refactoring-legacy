package pl.training.workshop.m6.s07_state.step1;

import java.math.BigDecimal;

import pl.training.workshop.m6.s07_state.OrderOperations;
import pl.training.workshop.m6.s07_state.OrderStatus;
import pl.training.workshop.m6.s07_state.Payments;

/**
 * Krok 1: wartości stanów zamiast pola statusu - na razie bez żadnego zachowania.
 *
 * <p>{@code OrderState} ma wszystkie cztery etapy, a każda jego operacja domyślnie zgłasza błąd. Warunki
 * w metodach zamówienia zostały te same, porównują tylko {@code state} zamiast {@code status}. Wyodrębnione
 * {@code charge()} i {@code refund()} to miejsca, przez które stany będą działać na kontekście.
 *
 * <p>Ten krok niczego jeszcze nie upraszcza. Przygotowuje miejsce, do którego w kolejnych krokach trafią
 * gałęzie warunków, i nie może zmienić zachowania, bo logika jest ta sama.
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
        if (state == OrderState.NEW) {
            charge();
            state = OrderState.PAID;
        } else {
            throw new IllegalStateException("cannot pay order in state " + state);
        }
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
