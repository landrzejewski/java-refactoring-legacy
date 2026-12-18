package pl.training.exercises.m6.ex05_discount_factory.solution.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Rabat z kuponu. Metody tworzące {@link #percentage(int)} i {@link #fixed(int)} nazywają rodzaj rabatu,
 * a konstruktor z przełącznikiem {@code boolean} jest prywatny.
 */
public final class Discount {
    private final int value;
    private final boolean percentage;

    private Discount(int value, boolean percentage) {
        this.value = value;
        this.percentage = percentage;
    }

    /** Rabat procentowy, np. {@code percentage(10)} to 10%. */
    public static Discount percentage(int percent) {
        return new Discount(percent, true);
    }

    /** Rabat kwotowy w pełnych złotych, np. {@code fixed(15)} to 15 zł. */
    public static Discount fixed(int zloty) {
        return new Discount(zloty, false);
    }

    public BigDecimal applyTo(BigDecimal amount) {
        BigDecimal result = percentage
                ? amount.subtract(amount.multiply(BigDecimal.valueOf(value)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
                : amount.subtract(BigDecimal.valueOf(value));
        return result.signum() < 0 ? new BigDecimal("0.00") : result;
    }
}
