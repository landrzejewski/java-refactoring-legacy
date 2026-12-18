package pl.training.exercises.m6.ex05_discount_factory.start.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Rabat z kuponu: procentowy albo kwotowy. O rodzaju decyduje drugi argument konstruktora:
 * {@code new Discount(10, true)} to 10%, a {@code new Discount(15, false)} to 15 zł.
 */
public class Discount {
    private final int value;
    private final boolean percentage;

    public Discount(int value, boolean percentage) {
        this.value = value;
        this.percentage = percentage;
    }

    public BigDecimal applyTo(BigDecimal amount) {
        BigDecimal result = percentage
                ? amount.subtract(amount.multiply(BigDecimal.valueOf(value)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
                : amount.subtract(BigDecimal.valueOf(value));
        return result.signum() < 0 ? new BigDecimal("0.00") : result;
    }
}
