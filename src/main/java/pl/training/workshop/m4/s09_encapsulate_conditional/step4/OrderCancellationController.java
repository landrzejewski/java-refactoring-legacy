package pl.training.workshop.m4.s09_encapsulate_conditional.step4;

import java.time.LocalDateTime;

import pl.training.workshop.m4.s09_encapsulate_conditional.Payments;

/**
 * Krok 3: reguła przeniesiona do zamówienia - kontroler pyta {@code order.isCancellable(now)}
 * i niczego już nie wie o datach ani polach.
 */
public class OrderCancellationController {
    private final Payments payments;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderCancellationController(Payments payments) {
        this.payments = payments;
    }

    /** Czy pokazać klientowi przycisk „Anuluj”. */
    public boolean canCancel(Order order, LocalDateTime now) {
        return order.isCancellable(now);
    }

    public String cancel(Order order, LocalDateTime now) {
        if (order.isCancellable(now)) {
            payments.refund(order.id());
            order.markCancelled();
            return "CANCELLED";
        }
        return "REJECTED";
    }
}
