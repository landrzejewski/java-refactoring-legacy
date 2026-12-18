package pl.training.workshop.m5.s00b_dispatch_overloading.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Start: opłaty jako trzy PRZECIĄŻENIA o spokrewnionych typach parametrów (Bloch, Item 52). Kompilator wybiera
 * wersję według zadeklarowanego typu argumentu, a nie według klasy obiektu.
 */
public class PaymentFeeCalculator {
    static final BigDecimal CASH_ON_DELIVERY_FEE = new BigDecimal("5.00");
    static final BigDecimal CARD_RATE = new BigDecimal("0.015");
    static final BigDecimal BLIK_FEE = new BigDecimal("0.50");

    public BigDecimal fee(Payment payment) {
        return CASH_ON_DELIVERY_FEE;
    }

    public BigDecimal fee(CardPayment payment) {
        return payment.amount().multiply(CARD_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal fee(BlikPayment payment) {
        return BLIK_FEE;
    }
}
