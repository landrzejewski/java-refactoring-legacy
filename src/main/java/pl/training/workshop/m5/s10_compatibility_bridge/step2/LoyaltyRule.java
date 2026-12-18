package pl.training.workshop.m5.s10_compatibility_bridge.step2;

import java.math.BigDecimal;

import pl.training.workshop.m5.s10_compatibility_bridge.RetailOrder;

/** Rabat dla posiadaczy karty stałego klienta: 10 zł od zamówienia detalicznego. */
public class LoyaltyRule implements DiscountRule<RetailOrder> {
    private static final BigDecimal LOYALTY_DISCOUNT = new BigDecimal("10.00");

    @Override
    public Class<RetailOrder> supportedType() {
        return RetailOrder.class;
    }

    @Override
    public BigDecimal apply(RetailOrder order) {
        return order.hasLoyaltyCard() ? LOYALTY_DISCOUNT : BigDecimal.ZERO;
    }
}
