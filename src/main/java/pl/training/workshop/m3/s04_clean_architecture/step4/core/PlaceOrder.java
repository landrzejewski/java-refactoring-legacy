package pl.training.workshop.m3.s04_clean_architecture.step4.core;

import java.math.BigDecimal;

/**
 * Przypadek użycia „złóż zamówienie”: reguła cenowa i kolejność kroków. Zależy tylko od portów ze swojego
 * kręgu. Nie zna HTTP, SQL ani SMTP - można go testować z adapterami w pamięci (test jako adapter).
 */
public class PlaceOrder {
    private static final BigDecimal VAT_FACTOR = new BigDecimal("1.23");

    private final OrderRepository orders;
    private final CustomerNotifier notifier;

    public PlaceOrder(OrderRepository orders, CustomerNotifier notifier) {
        this.orders = orders;
        this.notifier = notifier;
    }

    public long place(String email, BigDecimal amount) {
        BigDecimal total = amount.multiply(VAT_FACTOR);
        long id = orders.save(email, total);
        notifier.orderPlaced(email, id, total);
        return id;
    }
}
