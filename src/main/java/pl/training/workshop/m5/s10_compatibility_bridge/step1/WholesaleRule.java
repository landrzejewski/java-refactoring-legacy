package pl.training.workshop.m5.s10_compatibility_bridge.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m5.s10_compatibility_bridge.Order;
import pl.training.workshop.m5.s10_compatibility_bridge.WholesaleOrder;

/** Rabat hurtowy: 5% od zamówień hurtowych za co najmniej 1000 zł. */
public class WholesaleRule implements DiscountRule {
    private static final BigDecimal THRESHOLD = new BigDecimal("1000.00");
    private static final BigDecimal RATE = new BigDecimal("0.05");

    @Override
    public Class<? extends Order> supportedType() {
        return WholesaleOrder.class;
    }

    public BigDecimal apply(WholesaleOrder order) {
        if (order.total().compareTo(THRESHOLD) < 0) {
            return BigDecimal.ZERO;
        }
        return order.total().multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
