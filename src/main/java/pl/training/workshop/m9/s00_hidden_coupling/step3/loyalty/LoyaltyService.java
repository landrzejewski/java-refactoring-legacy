package pl.training.workshop.m9.s00_hidden_coupling.step3.loyalty;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m9.s00_hidden_coupling.Database;

/** Program lojalnościowy: 1 punkt za każde pełne 10 zł. Członkostwo sprawdza w cudzej tabeli {@code customers}. */
public class LoyaltyService {
    private final Database db;

    public LoyaltyService(Database db) {
        this.db = db;
    }

    public void award(String customerId, BigDecimal orderTotal) {
        Map<String, Object> customer = db.select("customers", customerId);
        if (customer == null || !Boolean.TRUE.equals(customer.get("loyalty_member"))) {
            throw new IllegalStateException("customer " + customerId + " is not a loyalty member");
        }
        int points = orderTotal.intValue() / 10;
        Map<String, Object> account = db.select("loyalty_points", customerId);
        if (account == null) {
            db.insert("loyalty_points", customerId, Map.of("customer_id", customerId, "points", points));
        } else {
            db.update("loyalty_points", customerId, "points", (int) account.get("points") + points);
        }
    }
}
