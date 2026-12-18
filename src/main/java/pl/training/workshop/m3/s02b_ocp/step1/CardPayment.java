package pl.training.workshop.m3.s02b_ocp.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Płatność kartą: cała wiedza o tej metodzie trafia tutaj operacja po operacji. */
final class CardPayment implements PaymentMethod {
    private static final BigDecimal RATE = new BigDecimal("0.015");

    @Override
    public BigDecimal fee(BigDecimal amount) {
        return amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
