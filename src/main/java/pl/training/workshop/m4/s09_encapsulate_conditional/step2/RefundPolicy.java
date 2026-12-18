package pl.training.workshop.m4.s09_encapsulate_conditional.step2;

import java.time.LocalDateTime;

import pl.training.workshop.m4.s09_encapsulate_conditional.Status;

/**
 * Start: zwrot pieniędzy bez anulowania (np. reklamacja przed wysyłką). Warunek wygląda jak reguła
 * anulowania, ale używa {@code !isBefore}, więc obejmuje też chwilę równą granicy.
 */
public class RefundPolicy {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public RefundPolicy() {
    }

    public boolean canRefund(Order order, LocalDateTime now) {
        return order.status() == Status.PAID
                && order.shippedAt() == null
                && !order.paidAt().plusDays(14).isBefore(now);
    }
}
