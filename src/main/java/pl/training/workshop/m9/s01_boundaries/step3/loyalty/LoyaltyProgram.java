package pl.training.workshop.m9.s01_boundaries.step3.loyalty;

import java.math.BigDecimal;

/**
 * Wejście modułu lojalności. Moduł zamówień mówi tylko, że klient zapłacił za zamówienie o danej wartości.
 * Ile punktów się należy i gdzie je zapisać, decyduje lojalność (Tell, Don't Ask na poziomie modułu).
 */
public class LoyaltyProgram {
    private final PointsLedger ledger;
    private final PointsPolicy policy = new PointsPolicy();

    public LoyaltyProgram(PointsLedger ledger) {
        this.ledger = ledger;
    }

    /** Nalicza punkty za opłacone zamówienie i zwraca liczbę przyznanych punktów. */
    public int awardFor(String customerId, BigDecimal orderTotal) {
        int earned = policy.pointsFor(orderTotal);
        ledger.add(customerId, earned);
        return earned;
    }

    public int balanceOf(String customerId) {
        return ledger.balanceOf(customerId);
    }
}
