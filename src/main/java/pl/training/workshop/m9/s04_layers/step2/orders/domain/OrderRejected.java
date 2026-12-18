package pl.training.workshop.m9.s04_layers.step2.orders.domain;

/** Zamówienie narusza regułę dziedziny. Treść to powód odrzucenia, np. {@code "too many lines"}. */
public class OrderRejected extends RuntimeException {
    public OrderRejected(String reason) {
        super(reason);
    }
}
