package pl.training.workshop.m6.s10_adapter;

/** Dziennik odmów płatności w sklepie (pojęcie klienta, nie dostawcy). */
public interface DeclineLog {
    void declined(String orderId, String reason);
}
