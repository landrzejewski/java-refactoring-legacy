package pl.training.workshop.m4.s09_encapsulate_conditional.step3;

import java.time.LocalDateTime;
import java.time.Period;

import pl.training.workshop.m4.s09_encapsulate_conditional.Status;

/**
 * Krok 3: reguła anulowania należy do zamówienia, które ma wszystkie potrzebne dane (4.5). Okres
 * dostał nazwę i typ: {@code Period}. Kolejność części warunku jest ta sama co w oryginale, więc
 * {@code withinCancellationPeriod} nadal wykonuje się tylko dla opłaconych zamówień z datą płatności.
 */
public class Order {
    private static final Period CANCELLATION_PERIOD = Period.ofDays(14);

    private final String id;
    private Status status;
    private final LocalDateTime paidAt;
    private final LocalDateTime shippedAt;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Order(String id, Status status, LocalDateTime paidAt, LocalDateTime shippedAt) {
        this.id = id;
        this.status = status;
        this.paidAt = paidAt;
        this.shippedAt = shippedAt;
    }

    public String id() {
        return id;
    }

    public Status status() {
        return status;
    }

    public LocalDateTime paidAt() {
        return paidAt;
    }

    public LocalDateTime shippedAt() {
        return shippedAt;
    }

    /** Czy klient może anulować zamówienie: opłacone, niewysłane, przed upływem okresu anulowania. */
    public boolean isCancellable(LocalDateTime now) {
        return status == Status.PAID && shippedAt == null && withinCancellationPeriod(now);
    }

    private boolean withinCancellationPeriod(LocalDateTime now) {
        return paidAt.plus(CANCELLATION_PERIOD).isAfter(now);
    }

    public void markCancelled() {
        status = Status.CANCELLED;
    }
}
