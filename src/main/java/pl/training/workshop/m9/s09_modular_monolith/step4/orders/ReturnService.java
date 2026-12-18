package pl.training.workshop.m9.s09_modular_monolith.step4.orders;

import pl.training.workshop.m9.s09_modular_monolith.step4.common.DomainEvents;
import pl.training.workshop.m9.s09_modular_monolith.step4.common.LegacyDb;
import pl.training.workshop.m9.s09_modular_monolith.step4.common.LegacyPaymentGateway;

/** Zwroty po dostawie. Po zwrocie pieniędzy publikuje {@link ItemReturned} - punkty odbiera lojalność. */
public class ReturnService {
    private final DomainEvents events;

    public ReturnService(DomainEvents events) {
        this.events = events;
    }

    public double returnItem(String orderId, String sku, int qty, int daysSinceDelivery, String card) {
        Object[] o = LegacyDb.ORDERS.get(orderId);
        if (o == null || (int) o[5] != 2) {
            return 0;
        }
        Object[] p = LegacyDb.PRODUCTS.get(sku);
        double value = (double) p[2] * qty;
        double refund;
        if (daysSinceDelivery > 30) {
            refund = 0;
        } else if (daysSinceDelivery > 14) {
            refund = Math.max(0, value / 2 - 10);
        } else {
            refund = value;
        }
        if (refund > 0) {
            p[4] = (int) p[4] + qty;
            LegacyPaymentGateway.refund(card, refund);
            events.publish(new ItemReturned(orderId, (String) o[1], refund));
        }
        LegacyDb.AUDIT.add("return " + orderId + " " + sku + " " + refund);
        return refund;
    }
}
