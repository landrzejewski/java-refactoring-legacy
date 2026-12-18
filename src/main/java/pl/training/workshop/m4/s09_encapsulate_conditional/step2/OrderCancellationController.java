package pl.training.workshop.m4.s09_encapsulate_conditional.step2;

import java.time.LocalDateTime;

import pl.training.workshop.m4.s09_encapsulate_conditional.Payments;
import pl.training.workshop.m4.s09_encapsulate_conditional.Status;

/**
 * Krok 2: cały warunek wyodrębniony do metody nazwanej według reguły - {@code isCancellable}. Oba miejsca,
 * które zapisywały regułę osobno, pytają teraz o nią (Consolidate Conditional Expression).
 *
 * <p>{@code isCancellable} to zapytanie: niczego nie zmienia, więc przycisk w panelu może je wołać
 * dowolnie często (Command-Query Separation).
 */
public class OrderCancellationController {
    private final Payments payments;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderCancellationController(Payments payments) {
        this.payments = payments;
    }

    /** Czy pokazać klientowi przycisk „Anuluj”. */
    public boolean canCancel(Order order, LocalDateTime now) {
        return isCancellable(order, now);
    }

    public String cancel(Order order, LocalDateTime now) {
        if (isCancellable(order, now)) {
            payments.refund(order.id());
            order.markCancelled();
            return "CANCELLED";
        }
        return "REJECTED";
    }

    private boolean isCancellable(Order order, LocalDateTime now) {
        return isPaid(order) && isNotShipped(order) && withinCancellationPeriod(order, now);
    }

    private boolean isPaid(Order order) {
        return order.status() == Status.PAID;
    }

    private boolean isNotShipped(Order order) {
        return order.shippedAt() == null;
    }

    private boolean withinCancellationPeriod(Order order, LocalDateTime now) {
        return order.paidAt().plusDays(14).isAfter(now);
    }
}
