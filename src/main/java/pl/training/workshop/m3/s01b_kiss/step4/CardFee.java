package pl.training.workshop.m3.s01b_kiss.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Opłata za płatność kartą. Właściciel wiedzy: umowa z operatorem płatności. */
final class CardFee {
    private static final BigDecimal RATE = new BigDecimal("0.015");
    private static final BigDecimal MIN = new BigDecimal("0.50");

    BigDecimal of(BigDecimal amount) {
        BigDecimal fee = amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
        return fee.max(MIN);
    }
}
