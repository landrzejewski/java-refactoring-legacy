package pl.training.exercises.finale_returns.start.orders;

/** Kody statusu zapisywane w kolumnie {@code ORDERS.status}. Szczegół wewnętrzny modułu zamówień. */
public final class OrderStatusCodes {
    public static final String PAID = "PAID";
    public static final String DELIVERED = "DELIVERED";
    public static final String PARTIALLY_RETURNED = "PARTIALLY_RETURNED";
    public static final String RETURNED = "RETURNED";

    private OrderStatusCodes() {
    }
}
