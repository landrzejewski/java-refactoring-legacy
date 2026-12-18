package pl.training.workshop.m7.s04_remove_duplication.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Jedyne miejsce reguły rabatu ilościowego: 5% od 10 sztuk, rabat zaokrąglony do grosza HALF_UP (slajd 7.4).
 * Bez parametru logicznego „dla zgodności” - różnice kanałów zostają w kanałach.
 */
final class VolumeDiscount {
    private static final BigDecimal RATE = new BigDecimal("0.05");
    private static final int MIN_QUANTITY = 10;

    private VolumeDiscount() {
    }

    static BigDecimal apply(BigDecimal amount, int quantity) {
        if (quantity < MIN_QUANTITY) {
            return amount;
        }
        return amount.subtract(amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP));
    }
}
