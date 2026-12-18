package pl.training.exercises.m3.ex01a_free_shipping.solution;

import java.math.BigDecimal;
import java.util.List;

/** E-mail z potwierdzeniem. O darmowej dostawie rozstrzyga {@link FreeShippingRule}. */
class ConfirmationMail {
    private final FreeShippingRule rule;

    ConfirmationMail(FreeShippingRule rule) {
        this.rule = rule;
    }

    String shippingNote(List<BigDecimal> linePrices) {
        BigDecimal subtotal = rule.subtotal(linePrices);
        if (rule.isFree(subtotal)) {
            return "Dostawa gratis.";
        }
        return "Do darmowej dostawy brakuje " + rule.missing(subtotal) + " zł. Dostawa: " + rule.shipping(subtotal) + " zł.";
    }
}
