package pl.training.workshop.m9.s01_boundaries.step2.loyalty;

import java.math.BigDecimal;

/**
 * Reguła naliczania punktów, przeniesiona z modułu zamówień (Move Method). Leży przy danych, których dotyczy
 * (księga punktów), i u działu, który ją zmienia - to odpowiedzi na pytania 1 i 3 ze slajdu 9.1.
 */
public class PointsPolicy {
    /** 1 punkt za każde pełne 10 zł: 99,99 zł daje 9 punktów, nie 10. */
    public int pointsFor(BigDecimal orderTotal) {
        return orderTotal.intValue() / 10;
    }
}
