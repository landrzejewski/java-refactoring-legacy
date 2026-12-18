package pl.training.workshop.m9.s00_hidden_coupling.step2.payments;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m9.s00_hidden_coupling.Database;
import pl.training.workshop.m9.s00_hidden_coupling.PaymentGateway;
import pl.training.workshop.m9.s00_hidden_coupling.step2.loyalty.LoyaltyService;

/**
 * Płatności. Nie importują niczego z modułu zamówień, a mimo to czytają wiersz zamówienia i same zmieniają
 * jego status na {@code "P"}. Program lojalnościowy wołają synchronicznie, przed zmianą statusu.
 */
public class PaymentService {
    private final Database db;
    private final PaymentGateway gateway;
    private final LoyaltyService loyalty;

    public PaymentService(Database db, PaymentGateway gateway, LoyaltyService loyalty) {
        this.db = db;
        this.gateway = gateway;
        this.loyalty = loyalty;
    }

    public void pay(String orderId) {
        Map<String, Object> order = db.select("orders", orderId);
        if (order == null) {
            throw new IllegalArgumentException("unknown order " + orderId);
        }
        if (!"N".equals(order.get("status"))) {
            throw new IllegalStateException("order " + orderId + " is not new");
        }
        BigDecimal total = (BigDecimal) order.get("total");
        gateway.charge(orderId, total);
        loyalty.award((String) order.get("customer_id"), total);
        db.update("orders", orderId, "status", "P");
    }
}
