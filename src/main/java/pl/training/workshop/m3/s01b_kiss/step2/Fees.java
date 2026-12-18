package pl.training.workshop.m3.s01b_kiss.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 2 (Inline złej abstrakcji): każda opłata ma własny, zwykły wzór i własne stałe. Kod jest teraz
 * podobny, ale to dwie różne wiedze: umowa z operatorem płatności i regulamin sklepu.
 */
final class Fees {
    private static final BigDecimal CARD_RATE = new BigDecimal("0.015");
    private static final BigDecimal CARD_MIN = new BigDecimal("0.50");

    private static final BigDecimal RETURN_RATE = new BigDecimal("0.015");
    private static final BigDecimal RETURN_MIN = new BigDecimal("0.50");
    private static final BigDecimal RETURN_CAP = new BigDecimal("9.99");

    private Fees() {
    }

    static BigDecimal cardFee(BigDecimal amount) {
        BigDecimal fee = amount.multiply(CARD_RATE).setScale(2, RoundingMode.HALF_UP);
        return fee.max(CARD_MIN);
    }

    static BigDecimal returnFee(BigDecimal amount) {
        BigDecimal fee = amount.multiply(RETURN_RATE).setScale(2, RoundingMode.HALF_UP);
        return fee.max(RETURN_MIN).min(RETURN_CAP);
    }
}
