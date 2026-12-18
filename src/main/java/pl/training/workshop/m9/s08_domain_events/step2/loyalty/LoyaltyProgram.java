package pl.training.workshop.m9.s08_domain_events.step2.loyalty;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m9.s08_domain_events.Database;
import pl.training.workshop.m9.s08_domain_events.step2.orders.OrderPaid;

/** Moduł lojalności: właściciel tabeli {@code loyalty_points}. Reguła: 1 punkt za każde pełne 10 zł. */
public class LoyaltyProgram {
    private final Database db;

    public LoyaltyProgram(Database db) {
        this.db = db;
    }

    /** Odbiorca zdarzenia: klienta i kwotę ma w zdarzeniu, nie wraca do modułu zamówień. */
    public void on(OrderPaid event) {
        int earned = event.total().divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
        db.inTransaction("loyalty.award", () -> db.table("loyalty_points").merge(event.customerId(), earned,
                (balance, added) -> (Integer) balance + (Integer) added));
    }

    public int balance(String customerId) {
        return (Integer) db.table("loyalty_points").getOrDefault(customerId, 0);
    }
}
