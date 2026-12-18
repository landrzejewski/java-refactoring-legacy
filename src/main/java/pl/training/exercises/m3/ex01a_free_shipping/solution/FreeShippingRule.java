package pl.training.exercises.m3.ex01a_free_shipping.solution;

import java.math.BigDecimal;
import java.util.List;

/** Jedyny właściciel reguły darmowej dostawy: próg, opłata i suma koszyka. */
final class FreeShippingRule {
    private static final BigDecimal FREE_FROM = new BigDecimal("200.00");
    private static final BigDecimal FEE = new BigDecimal("14.99");

    BigDecimal subtotal(List<BigDecimal> linePrices) {
        return linePrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    boolean isFree(BigDecimal subtotal) {
        return subtotal.compareTo(FREE_FROM) >= 0;
    }

    BigDecimal shipping(BigDecimal subtotal) {
        return isFree(subtotal) ? BigDecimal.ZERO.setScale(2) : FEE;
    }

    /** Ile brakuje do progu; ma sens tylko wtedy, gdy dostawa nie jest darmowa. */
    BigDecimal missing(BigDecimal subtotal) {
        return FREE_FROM.subtract(subtotal);
    }
}
