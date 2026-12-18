package pl.training.workshop.m5.s10_compatibility_bridge.step1;

import java.math.BigDecimal;

import pl.training.workshop.m5.s10_compatibility_bridge.Order;
import pl.training.workshop.m5.s10_compatibility_bridge.RetailOrder;

/** Rabat dla posiadaczy karty stałego klienta: 10 zł od zamówienia detalicznego. */
public class LoyaltyRule implements DiscountRule {
    private static final BigDecimal LOYALTY_DISCOUNT = new BigDecimal("10.00");

    @Override
    public Class<? extends Order> supportedType() {
        return RetailOrder.class;
    }

    public BigDecimal apply(RetailOrder order) {
        return order.hasLoyaltyCard() ? LOYALTY_DISCOUNT : BigDecimal.ZERO;
    }
}
