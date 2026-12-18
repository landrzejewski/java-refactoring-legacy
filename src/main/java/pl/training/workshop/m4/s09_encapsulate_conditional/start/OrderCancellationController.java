package pl.training.workshop.m4.s09_encapsulate_conditional.start;

import java.time.LocalDateTime;

import pl.training.workshop.m4.s09_encapsulate_conditional.Payments;
import pl.training.workshop.m4.s09_encapsulate_conditional.Status;

/**
 * Start: reguła „zamówienie można anulować” zapisana dwa razy jako porównania pól i dat - raz dla przycisku
 * w panelu klienta, raz dla samego anulowania (warunek ze slajdu 4.9).
 */
public class OrderCancellationController {
    private final Payments payments;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderCancellationController(Payments payments) {
        this.payments = payments;
    }

    /** Czy pokazać klientowi przycisk „Anuluj”. */
    public boolean canCancel(Order order, LocalDateTime now) {
        return order.status() == Status.PAID
                && order.shippedAt() == null
                && order.paidAt().plusDays(14).isAfter(now);
    }

    public String cancel(Order order, LocalDateTime now) {
        if (order.status() == Status.PAID
                && order.shippedAt() == null
                && order.paidAt().plusDays(14).isAfter(now)) {
            payments.refund(order.id());
            order.markCancelled();
            return "CANCELLED";
        }
        return "REJECTED";
    }
}
