package pl.training.workshop.m8.s03_preparatory.step2;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.workshop.m8.s03_preparatory.Cart;

/**
 * Reguły rabatów wyodrębnione z {@code CheckoutPricing.total} (commit 1: Extract Function). Kolejność
 * reguł i brak zaokrąglania pośredniego bez zmian - zaokrągla dopiero wywołujący.
 */
final class DiscountRules {
    private static final BigDecimal WELCOME_COUPON = new BigDecimal("0.90");
    private static final BigDecimal BIG_CART_FROM = new BigDecimal("300.00");
    private static final BigDecimal BIG_CART_DISCOUNT = new BigDecimal("20.00");

    private DiscountRules() {
    }

    static BigDecimal apply(Cart cart, BigDecimal subtotal, LocalDate orderDate) {
        BigDecimal total = subtotal;
        if ("WELCOME10".equals(cart.coupon())) {
            total = total.multiply(WELCOME_COUPON);
        }
        if (subtotal.compareTo(BIG_CART_FROM) >= 0) {
            total = total.subtract(BIG_CART_DISCOUNT);
        }
        return total;
    }
}
