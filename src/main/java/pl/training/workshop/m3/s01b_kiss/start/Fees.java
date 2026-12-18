package pl.training.workshop.m3.s01b_kiss.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Stream;

/**
 * Zła abstrakcja (Metz): opłata kartowa i opłata za zwrot były kiedyś liczone tym samym wzorem, więc ktoś
 * je połączył. Gdy regulamin dodał limit dla zwrotów, wspólna metoda dostała flagę. Do tego „sprytny”
 * jednolinijkowy strumień: krótszy niż trzy instrukcje, ale trudniejszy do przeczytania.
 */
final class Fees {
    private static final BigDecimal RATE = new BigDecimal("0.015");
    private static final BigDecimal MIN = new BigDecimal("0.50");
    private static final BigDecimal CAP = new BigDecimal("9.99");

    private Fees() {
    }

    static BigDecimal fee(BigDecimal amount, boolean isReturn) {
        return Stream.of(amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP)).map(f -> f.max(MIN)).map(f -> isReturn ? f.min(CAP) : f).findFirst().orElseThrow();
    }
}
