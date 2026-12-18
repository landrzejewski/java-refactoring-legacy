package pl.training.workshop.m6.s17_pattern_cost.step3;

import java.math.BigDecimal;

import pl.training.workshop.m6.s17_pattern_cost.Loyalty;
import pl.training.workshop.m6.s17_pattern_cost.Tier;

/**
 * Krok 3: moduł lojalności bez pośrednictwa, które niczego nie wybierało. Reguła punktów jest w
 * {@code PointsStrategy}, mnożnik i bonus w {@code LoyaltyPointsProcessor}. Każdą da się przeczytać w jednym pliku.
 */
public class LoyaltyService implements Loyalty {
    private final LoyaltyPointsProcessor processor = new LoyaltyPointsProcessor(new PointsStrategy());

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
