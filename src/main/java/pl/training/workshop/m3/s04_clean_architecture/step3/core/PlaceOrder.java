package pl.training.workshop.m3.s04_clean_architecture.step3.core;

import java.math.BigDecimal;

import pl.training.workshop.m3.s04_clean_architecture.Jdbc;
import pl.training.workshop.m3.s04_clean_architecture.Smtp;
import pl.training.workshop.m3.s04_clean_architecture.step3.adapter.JdbcOrderRepository;
import pl.training.workshop.m3.s04_clean_architecture.step3.adapter.SmtpCustomerNotifier;

/**
 * Krok 3: przypadek użycia i porty w {@code core}, adaptery i kontroler w {@code adapter}. Konstruktor wygody
 * {@code PlaceOrder(Jdbc, Smtp)} tworzy adaptery, więc {@code core} importuje {@code adapter} - test
 * architektury zapisuje to naruszenie w stanie bazowym zapadki. Usunie je krok 4 (korzeń kompozycji).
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
