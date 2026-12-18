package pl.training.workshop.m9.s04_layers.step1.orders;

/** Zamówienie narusza regułę dziedziny. Treść to powód odrzucenia, np. {@code "too many lines"}. */
public class OrderRejected extends RuntimeException {
    public OrderRejected(String reason) {
        super(reason);
    }
}
