package pl.training.workshop.m6.s17_pattern_cost.step1;

import java.math.BigDecimal;

import pl.training.workshop.m6.s17_pattern_cost.Loyalty;
import pl.training.workshop.m6.s17_pattern_cost.Tier;

/**
 * Krok 1: fabryka wklejona (Inline Class). Konstruktor jest wywołany wprost - fabryka nie miała reguły wyboru.
 */
public class LoyaltyService implements Loyalty {
    private final AbstractPointsProcessor processor = new LoyaltyPointsProcessor(new DefaultPointsStrategy());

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
