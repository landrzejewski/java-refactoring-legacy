package pl.training.workshop.m9.s02_anemic_model.step4;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s02_anemic_model.OrderStatus;

/**
 * Krok 4: zamiast {@code setStatus} operacje dziedzinowe {@link #markPaid()} i {@link #cancel()} (Tell, Don't Ask).
 * Reguły etapów przeniesione z {@link OrderService}. Nie da się już ustawić dowolnego etapu z zewnątrz.
 */
public class Order {
    private static final int MAX_LINES = 20;

    private final String id;
    private final String customerId;
    private final List<OrderLine> lines = new ArrayList<>();
    private OrderStatus status = OrderStatus.OPEN;
    private BigDecimal total = BigDecimal.ZERO;

    public Order(String id, String customerId) {
        this.id = id;
        this.customerId = customerId;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    /** Dodaje pozycję po sprawdzeniu wszystkich reguł. Kolejność sprawdzeń decyduje o zgłaszanym błędzie. */
    public void addLine(String sku, int quantity, BigDecimal unitPrice) {
        if (status != OrderStatus.OPEN) {
            throw new IllegalStateException("order " + id + " is not open");
        }
        if (lines.size() >= MAX_LINES) {
            throw new IllegalStateException("order " + id + " cannot have more than " + MAX_LINES + " lines");
        }
        lines.add(new OrderLine(sku, quantity, unitPrice));
        total = total.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void markPaid() {
        if (status != OrderStatus.OPEN) {
            throw new IllegalStateException("order " + id + " cannot be paid in status " + status);
        }
        if (lines.isEmpty()) {
            throw new IllegalStateException("order " + id + " has no lines");
        }
        status = OrderStatus.PAID;
    }

    public void cancel() {
        if (status == OrderStatus.PAID) {
            throw new IllegalStateException("paid order " + id + " cannot be cancelled");
        }
        status = OrderStatus.CANCELLED;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
