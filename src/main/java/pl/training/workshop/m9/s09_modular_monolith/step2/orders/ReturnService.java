package pl.training.workshop.m9.s09_modular_monolith.step2.orders;

import pl.training.workshop.m9.s09_modular_monolith.step2.common.LegacyDb;
import pl.training.workshop.m9.s09_modular_monolith.step2.common.LegacyPaymentGateway;
import pl.training.workshop.m9.s09_modular_monolith.step2.loyalty.LoyaltyProgram;

/** Zwroty po dostawie. Po zwrocie pieniędzy odbiera punkty przez program lojalnościowy. */
public class ReturnService {
    private final LoyaltyProgram loyalty;

    public ReturnService(LoyaltyProgram loyalty) {
        this.loyalty = loyalty;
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
            loyalty.revokePoints(orderId, refund);
        }
        LegacyDb.AUDIT.add("return " + orderId + " " + sku + " " + refund);
        return refund;
    }
}
