package pl.training.workshop.m6.s17_pattern_cost.start;

import java.math.BigDecimal;

import pl.training.workshop.m6.s17_pattern_cost.Loyalty;
import pl.training.workshop.m6.s17_pattern_cost.Tier;

/**
 * Start: moduł lojalności z trzema warstwami pośrednictwa, z których żadna nie ma drugiego wariantu.
 *
 * <p>Żeby ustalić, ile punktów dostaje stały klient, czytelnik przechodzi przez fabrykę, interfejs strategii,
 * jej jedyną implementację, abstrakcyjny procesor i jego jedyną podklasę.
 */
public class LoyaltyService implements Loyalty {
    private final AbstractPointsProcessor processor = new LoyaltyPointsProcessor(PointsStrategyFactory.create());

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoyaltyService() {
    }

    @Override
    public int pointsForOrder(Tier tier, BigDecimal total) {
        return processor.forOrder(tier, total);
    }

    @Override
    public int pointsForReturn(Tier tier, BigDecimal refund) {
        return processor.forReturn(tier, refund);
    }

    @Override
    public int tierBonus(Tier tier) {
        return processor.tierBonus(tier);
    }
}
