package pl.training.workshop.m4.s09_encapsulate_conditional.start;

import java.time.LocalDateTime;

import pl.training.workshop.m4.s09_encapsulate_conditional.Status;

/** Start: zamówienie bez żadnych reguł - tylko dane. Dla NEW {@code paidAt} jest {@code null}. */
public class Order {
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

    public void markCancelled() {
        status = Status.CANCELLED;
    }
}
