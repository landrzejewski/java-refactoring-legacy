package pl.training.workshop.m3.s01a_dry.step1;

import java.math.BigDecimal;

/** Moduł zamówień. Pierwsza kopia reguły zastąpiona odwołaniem do {@link LoyaltyDiscount}. */
class OrderConfirmation {
    private final LoyaltyDiscount loyalty;

    OrderConfirmation(LoyaltyDiscount loyalty) {
        this.loyalty = loyalty;
    }

    BigDecimal total(Customer customer, BigDecimal cartTotal) {
        return loyalty.apply(customer, cartTotal);
    }
}
