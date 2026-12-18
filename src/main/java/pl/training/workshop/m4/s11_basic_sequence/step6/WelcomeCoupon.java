package pl.training.workshop.m4.s11_basic_sequence.step6;

import java.math.BigDecimal;

/**
 * Krok 5: kupon powitalny wyodrębniony z {@code CheckoutService} (Extract Class, 4.6): kod kuponu, kwota
 * rabatu i reguła, kiedy działa. Kolejność części warunku jest ta sama co przed wklejeniem w kroku 4.
 */
class WelcomeCoupon {
    private static final String CODE = "WITAJ20";
    private static final BigDecimal DISCOUNT = new BigDecimal("20.00");

    boolean appliesTo(String couponCode, Customer customer) {
        return couponCode != null && couponCode.equals(CODE) && customer.isFirstOrder();
    }

    BigDecimal applyTo(BigDecimal total) {
        return total.subtract(DISCOUNT).max(BigDecimal.ZERO);
    }
}
