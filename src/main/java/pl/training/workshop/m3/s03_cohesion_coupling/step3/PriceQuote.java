package pl.training.workshop.m3.s03_cohesion_coupling.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 2: komplet danych w jednym wywołaniu zamiast protokołu {@code setCustomer -> addLine -> applyDiscount
 * -> calculate}. Złej kolejności nie da się już zapisać; obiekt jest niezmienny.
 */
record PriceQuote(BigDecimal total) {
    private static final BigDecimal LOYALTY_DISCOUNT = new BigDecimal("0.05");

    static PriceQuote of(boolean loyalCustomer, int quantity, BigDecimal unitPrice) {
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal discount = loyalCustomer ? subtotal.multiply(LOYALTY_DISCOUNT) : BigDecimal.ZERO;
        return new PriceQuote(subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP));
    }
}
