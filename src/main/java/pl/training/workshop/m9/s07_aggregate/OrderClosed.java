package pl.training.workshop.m9.s07_aggregate;

/** Zamówienie opłacone nie przyjmuje zmian. Komunikat należy do zachowania obserwowalnego. */
public class OrderClosed extends RuntimeException {
    public OrderClosed(String orderId) {
        super(String.format("order %s is closed", orderId));
    }
}
