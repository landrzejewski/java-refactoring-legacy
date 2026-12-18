package pl.training.workshop.m9.s09_modular_monolith.step4.loyalty;

import pl.training.workshop.m9.s09_modular_monolith.step4.common.DomainEvents;
import pl.training.workshop.m9.s09_modular_monolith.step4.customers.CustomerService;
import pl.training.workshop.m9.s09_modular_monolith.step4.orders.ItemReturned;
import pl.training.workshop.m9.s09_modular_monolith.step4.orders.OrderPaid;

/**
 * Krok 3 (komunikacja): program lojalnościowy reaguje na zdarzenia zamówień zamiast być przez nie wołany.
 * Zależność ma jeden kierunek - lojalność zna zdarzenia zamówień, zamówienia nie znają lojalności - więc cykl
 * zniknął. Dane potrzebne regule (klient, kwota) przychodzą w zdarzeniu, a liczbę zamówień klienta podaje
 * właściciel tabeli klientów.
 *
 * <p>Szyna jest synchroniczna: punkty są naliczane w tej samej chwili co dotąd, a wyjątek lojalności nadal
 * przerwałby płatność (sprzężenie czasowe zostaje - slajd 9.8).
 */
public class LoyaltyProgram {
    private final PointsLedger ledger = new PointsLedger();
    private final CustomerService customers;

    public LoyaltyProgram(CustomerService customers, DomainEvents events) {
        this.customers = customers;
        events.subscribe(OrderPaid.class, this::onOrderPaid);
        events.subscribe(ItemReturned.class, this::onItemReturned);
    }

    public int points(String customerId) {
        return ledger.balance(customerId);
    }

    /** Nalicza punkty za opłacone zamówienie: 1 pkt za każde pełne 10 zł, stały klient (10+ zamówień) podwójnie. */
    private void onOrderPaid(OrderPaid event) {
        ledger.add(event.customerId(), pointsFor(event.customerId(), event.total()));
    }

    /** Odbiera punkty za zwrot - według tej samej reguły, saldo nie spada poniżej zera. */
    private void onItemReturned(ItemReturned event) {
        ledger.subtract(event.customerId(), pointsFor(event.customerId(), event.refund()));
    }

    private int pointsFor(String customerId, double amount) {
        int points = (int) (amount / 10);
        if (customers.ordersCount(customerId) >= 10) {
            points = points * 2;
        }
        return points;
    }
}
