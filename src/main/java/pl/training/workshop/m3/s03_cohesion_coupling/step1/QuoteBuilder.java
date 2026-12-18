package pl.training.workshop.m3.s03_cohesion_coupling.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Sprzężenie przez protokół wywołań (slajd 3.3 „Sprzężenie niewidoczne w kodzie”): trzeba wołać
 * {@code setCustomer}, {@code addLine}, {@code applyDiscount}, a dopiero potem {@code calculate}. Rabat
 * zastosowany przed dodaniem pozycji wynosi zero - kompilator tej kolejności nie sprawdzi.
 */
class QuoteBuilder {
    private static final BigDecimal LOYALTY_DISCOUNT = new BigDecimal("0.05");

    private boolean loyal;
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal discount = BigDecimal.ZERO;

    void setCustomer(boolean loyalCustomer) {
        this.loyal = loyalCustomer;
    }

    void addLine(int quantity, BigDecimal unitPrice) {
        subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    void applyDiscount() {
        discount = loyal ? subtotal.multiply(LOYALTY_DISCOUNT) : BigDecimal.ZERO;
    }

    BigDecimal calculate() {
        return subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
    }
}
