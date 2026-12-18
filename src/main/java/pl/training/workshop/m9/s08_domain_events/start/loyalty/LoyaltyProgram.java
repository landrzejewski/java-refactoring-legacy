package pl.training.workshop.m9.s08_domain_events.start.loyalty;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m9.s08_domain_events.Database;
import pl.training.workshop.m9.s08_domain_events.start.orders.OrderView;
import pl.training.workshop.m9.s08_domain_events.start.orders.Orders;

/** Moduł lojalności: właściciel tabeli {@code loyalty_points}. Reguła: 1 punkt za każde pełne 10 zł. */
public class LoyaltyProgram {
    private final Database db;
    private final Orders orders;

    public LoyaltyProgram(Database db, Orders orders) {
        this.db = db;
        this.orders = orders;
    }

    /** Dostaje tylko numer zamówienia, więc po klienta i kwotę musi wrócić do modułu zamówień - cykl. */
    public void awardFor(String orderId) {
        OrderView order = orders.find(orderId);
        int earned = order.total().divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
        db.inTransaction("loyalty.award", () -> db.table("loyalty_points").merge(order.customerId(), earned,
                (balance, added) -> (Integer) balance + (Integer) added));
    }

    public int balance(String customerId) {
        return (Integer) db.table("loyalty_points").getOrDefault(customerId, 0);
    }
}
