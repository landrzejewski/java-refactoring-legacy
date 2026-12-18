package pl.training.workshop.m3.s04_clean_architecture.step2.web;

import java.math.BigDecimal;

import pl.training.workshop.m3.s04_clean_architecture.Jdbc;
import pl.training.workshop.m3.s04_clean_architecture.Smtp;

/**
 * Krok 2: przypadek użycia zależy od portów zdefiniowanych obok niego. Konstruktor wygody
 * {@code PlaceOrder(Jdbc, Smtp)} zostaje na razie, żeby kontroler się nie zmienił - usunie go krok 4.
 */
public class PlaceOrder {
    private static final BigDecimal VAT_FACTOR = new BigDecimal("1.23");

    private final OrderRepository orders;
    private final CustomerNotifier notifier;

    public PlaceOrder(OrderRepository orders, CustomerNotifier notifier) {
        this.orders = orders;
        this.notifier = notifier;
    }

    public PlaceOrder(Jdbc jdbc, Smtp smtp) {
        this(new JdbcOrderRepository(jdbc), new SmtpCustomerNotifier(smtp));
    }

    public long place(String email, BigDecimal amount) {
        BigDecimal total = amount.multiply(VAT_FACTOR);
        long id = orders.save(email, total);
        notifier.orderPlaced(email, id, total);
        return id;
    }
}
