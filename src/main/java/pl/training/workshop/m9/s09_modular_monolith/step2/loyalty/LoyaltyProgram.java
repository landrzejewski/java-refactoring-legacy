package pl.training.workshop.m9.s09_modular_monolith.step2.loyalty;

import pl.training.workshop.m9.s09_modular_monolith.step2.customers.CustomerService;
import pl.training.workshop.m9.s09_modular_monolith.step2.orders.OrderService;

/**
 * Krok 2 (dane): program lojalnościowy jest właścicielem tabeli punktów ({@link PointsLedger}), a cudze
 * tabele czyta wyłącznie przez interfejsy ich właścicieli: zamówienia przez {@link OrderService},
 * liczbę zamówień klienta przez {@link CustomerService}.
 *
 * <p>Sprzężenie przez bazę zniknęło, ale przeszło do kodu i teraz je widać: zamówienia wołają lojalność,
 * a lojalność pyta zamówienia - cykl {@code loyalty <-> orders}. Widać go nawet w składaniu obiektów:
 * żadnego z modułów nie da się utworzyć bez drugiego, więc zamówienia trzeba dołączyć setterem.
 */
public class LoyaltyProgram {
    private final PointsLedger ledger = new PointsLedger();
    private final CustomerService customers;
    private OrderService orders;

    public LoyaltyProgram(CustomerService customers) {
        this.customers = customers;
    }

    /** Wiązanie cyklu: zamówienia potrzebują lojalności w konstruktorze, lojalność zamówień - tutaj. */
    public void connect(OrderService orders) {
        this.orders = orders;
    }

    /** Nalicza punkty za opłacone zamówienie: 1 pkt za każde pełne 10 zł, stały klient (10+ zamówień) podwójnie. */
    public int awardPoints(String orderId) {
        String customerId = orders.customerOf(orderId);
        int points = pointsFor(customerId, orders.totalOf(orderId));
        ledger.add(customerId, points);
        return points;
    }

    /** Odbiera punkty za zwrot - według tej samej reguły, saldo nie spada poniżej zera. */
    public int revokePoints(String orderId, double refund) {
        String customerId = orders.customerOf(orderId);
        int points = pointsFor(customerId, refund);
        ledger.subtract(customerId, points);
        return points;
    }

    public int points(String customerId) {
        return ledger.balance(customerId);
    }

    private int pointsFor(String customerId, double amount) {
        int points = (int) (amount / 10);
        if (customers.ordersCount(customerId) >= 10) {
            points = points * 2;
        }
        return points;
    }
}
