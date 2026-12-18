package pl.training.exercises.m1.ex02_picking_fee.solution;

import java.math.BigDecimal;

/**
 * Opłata za kompletację jako statyczna czysta funkcja: bez terminala, bez drukarki, bez zegara.
 *
 * <p>Dopłata naliczana jest za linie POWYŻEJ 5 (od 6. linii), choć instrukcja WMS mówi „od 5. linii”.
 * Limit 15 zł obejmuje tylko opłatę za linie - dopłata za kruche dochodzi po limicie. Obie reguły są
 * utrwalone testami; zmiana którejkolwiek to decyzja kierownika magazynu, nie refaktoryzacja.
 */
public final class PickingFeeRule {
    static final BigDecimal BASE_FEE = new BigDecimal("2.50");
    static final int FREE_LINES = 5;
    static final BigDecimal PER_EXTRA_LINE = new BigDecimal("0.40");
    static final BigDecimal CAP = new BigDecimal("15.00");
    static final BigDecimal FRAGILE_SURCHARGE = new BigDecimal("3.00");

    private PickingFeeRule() {
    }

    public static BigDecimal fee(int lines, boolean fragile) {
        BigDecimal fee = BASE_FEE;
        if (lines > FREE_LINES) {
            fee = fee.add(PER_EXTRA_LINE.multiply(BigDecimal.valueOf(lines - FREE_LINES)));
        }
        fee = fee.min(CAP);
        if (fragile) {
            fee = fee.add(FRAGILE_SURCHARGE);
        }
        return fee;
    }
}
