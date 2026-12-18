package pl.training.workshop.m6.s08_observer;

import java.math.BigDecimal;

/** Zamówienie do zrealizowania. Wspólne dla wszystkich wariantów sceny. */
public class Order {
    private final String id;
    private final String customerId;
    private final String customerEmail;
    private final String reservationId;
    private final BigDecimal total;
    private boolean completed;

    public Order(String id, String customerId, String customerEmail, String reservationId, BigDecimal total) {
        this.id = id;
        this.customerId = customerId;
        this.customerEmail = customerEmail;
        this.reservationId = reservationId;
        this.total = total;
    }

    public void markCompleted() {
        completed = true;
    }

    public boolean completed() {
        return completed;
    }

    public String id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public String customerEmail() {
        return customerEmail;
    }

    public String reservationId() {
        return reservationId;
    }

    public BigDecimal total() {
        return total;
    }
}
