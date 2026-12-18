package pl.training.workshop.m6.s17_pattern_cost.step1;

import java.math.BigDecimal;

import pl.training.workshop.m6.s17_pattern_cost.Tier;

/**
 * Szkielet naliczania punktów (Metoda szablonowa) z jedną podklasą. Hierarchia bez różnic -
 * kandydat do spłaszczenia (Collapse Hierarchy).
 */
abstract class AbstractPointsProcessor {
    protected final PointsStrategy strategy;

    protected AbstractPointsProcessor(PointsStrategy strategy) {
        this.strategy = strategy;
    }

    int forOrder(Tier tier, BigDecimal total) {
        return strategy.points(total) * multiplier(tier);
    }

    int forReturn(Tier tier, BigDecimal refund) {
        return -strategy.points(refund) * multiplier(tier);
    }

    /** Hak: domyślnie brak bonusu. */
    int tierBonus(Tier tier) {
        return 0;
    }

    protected abstract int multiplier(Tier tier);
}
