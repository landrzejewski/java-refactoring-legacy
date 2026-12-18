package pl.training.workshop.m3.s01b_kiss.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Stream;

/**
 * Krok 1 (Remove Flag Argument, Fowler): klienci wołają jawne {@code cardFee} i {@code returnFee}.
 * Wspólna metoda z flagą jest już tylko prywatnym szczegółem.
 */
final class Fees {
    private static final BigDecimal RATE = new BigDecimal("0.015");
    private static final BigDecimal MIN = new BigDecimal("0.50");
    private static final BigDecimal CAP = new BigDecimal("9.99");

    private Fees() {
    }

    static BigDecimal cardFee(BigDecimal amount) {
        return fee(amount, false);
    }

    static BigDecimal returnFee(BigDecimal amount) {
        return fee(amount, true);
    }

    private static BigDecimal fee(BigDecimal amount, boolean isReturn) {
        return Stream.of(amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP)).map(f -> f.max(MIN)).map(f -> isReturn ? f.min(CAP) : f).findFirst().orElseThrow();
    }
}
