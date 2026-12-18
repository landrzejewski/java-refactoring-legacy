package pl.training.workshop.m1.s02_feedback_loop.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 2: reguła rabatu ilościowego jako statyczna, czysta funkcja. Nie czyta bazy, nie wysyła maili,
 * nie zależy od zegara - test wywołuje ją bezpośrednio i dostaje odpowiedź w milisekundach.
 */
public final class BulkDiscount {

    private BulkDiscount() {
    }

    /** Wartość linii po rabacie ilościowym; zaokrąglana jest cała linia po rabacie. */
    public static BigDecimal lineTotal(int qty, BigDecimal unitPrice) {
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
        // rabat ilościowy (regulamin: od 10 sztuk)
        if (qty > 10) {
            lineTotal = lineTotal.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);
        }
        return lineTotal;
    }
}
