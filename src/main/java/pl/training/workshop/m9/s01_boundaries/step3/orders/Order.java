package pl.training.workshop.m9.s01_boundaries.step3.orders;

import java.math.BigDecimal;

import pl.training.workshop.m9.s01_boundaries.OrderStatus;

/** Zamówienie: numer, klient, wartość i etap. */
public class Order {
    private final String id;
    private final String customerId;
    private final BigDecimal total;
    private OrderStatus status = OrderStatus.NEW;

    Order(String id, String customerId, BigDecimal total) {
        this.id = id;
        this.customerId = customerId;
        this.total = total;
    }

    public String id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public BigDecimal total() {
        return total;
    }

    public OrderStatus status() {
        return status;
    }

    void markPaid() {
        if (status != OrderStatus.NEW) {
            throw new IllegalStateException("order " + id + " is already paid");
        }
        status = OrderStatus.PAID;
    }
}
