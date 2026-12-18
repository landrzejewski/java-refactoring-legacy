package pl.training.workshop.m3.s01b_kiss.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Opłata za zwrot towaru. Właściciel wiedzy: regulamin sklepu. Dziś liczona prawie jak opłata kartowa,
 * ale zmienia się w innym czasie i z innego powodu - dlatego to osobna klasa, a nie wspólna metoda z flagą.
 */
final class ReturnFee {
    private static final BigDecimal RATE = new BigDecimal("0.015");
    private static final BigDecimal MIN = new BigDecimal("0.50");
    private static final BigDecimal CAP = new BigDecimal("9.99");

    BigDecimal of(BigDecimal amount) {
        BigDecimal fee = amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
        return fee.max(MIN).min(CAP);
    }
}
