package pl.training.workshop.m4.s09_encapsulate_conditional.step1;

import java.time.LocalDateTime;

import pl.training.workshop.m4.s09_encapsulate_conditional.Payments;
import pl.training.workshop.m4.s09_encapsulate_conditional.Status;

/**
 * Krok 1: najmniejsze części warunku nazwane metodami (⌥⌘M), w tej samej kolejności co w oryginale.
 *
 * <p>Metody, a nie zmienne: zmienna {@code withinPeriod} obliczyłaby {@code paidAt().plusDays(14)} przed
 * sprawdzeniem statusu i rzuciła NPE dla nowego zamówienia. Wywołania połączone {@code &&} zachowują
 * leniwe obliczanie - {@code withinCancellationPeriod} wykona się tylko dla opłaconych zamówień.
 */
public class OrderCancellationController {
    private final Payments payments;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderCancellationController(Payments payments) {
        this.payments = payments;
    }

    /** Czy pokazać klientowi przycisk „Anuluj”. */
    public boolean canCancel(Order order, LocalDateTime now) {
        return isPaid(order) && isNotShipped(order) && withinCancellationPeriod(order, now);
    }

    public String cancel(Order order, LocalDateTime now) {
        if (isPaid(order) && isNotShipped(order) && withinCancellationPeriod(order, now)) {
            payments.refund(order.id());
            order.markCancelled();
            return "CANCELLED";
        }
        return "REJECTED";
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
