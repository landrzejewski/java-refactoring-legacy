package pl.training.workshop.m1.s02_feedback_loop.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 3: pierwsza zmiana pod osłoną testów - nazwane stałe i jawny opis rozbieżności z regulaminem.
 *
 * <p>Krok 2: reguła rabatu ilościowego jako statyczna, czysta funkcja. Nie czyta bazy, nie wysyła maili,
 * nie zależy od zegara - test wywołuje ją bezpośrednio i dostaje odpowiedź w milisekundach.
 */
public final class BulkDiscount {

    /**
     * Rabat przysługuje dla liczby sztuk WIĘKSZEJ niż próg, czyli od 11 sztuk. Regulamin mówi o 10 -
     * rozbieżność jest utrwalona testem {@code discountStartsAt11_regulationSays10} i czeka na decyzję
     * właściciela cennika. Zmiana na {@code >=} to zmiana zachowania, nie refaktoryzacja.
     */
    static final int BULK_THRESHOLD = 10;
    static final BigDecimal BULK_RATE = new BigDecimal("0.95");

    private BulkDiscount() {
    }

    /** Wartość linii po rabacie ilościowym; zaokrąglana jest cała linia po rabacie. */
    public static BigDecimal lineTotal(int qty, BigDecimal unitPrice) {
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
        if (qty > BULK_THRESHOLD) {
            lineTotal = lineTotal.multiply(BULK_RATE).setScale(2, RoundingMode.HALF_UP);
        }
        return lineTotal;
    }
}
