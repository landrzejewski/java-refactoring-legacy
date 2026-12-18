package pl.training.workshop.m6.s17_pattern_cost.start;

import pl.training.workshop.m6.s17_pattern_cost.Tier;

/** Jedyna podklasa procesora: mnożnik dla stałego klienta i bonus za awans. */
class LoyaltyPointsProcessor extends AbstractPointsProcessor {
    LoyaltyPointsProcessor(PointsStrategy strategy) {
        super(strategy);
    }

    @Override
    protected int multiplier(Tier tier) {
        switch (tier) {
            case REGULAR:
                return 2; // stały klient: punkty podwójnie
            default:
                return 1;
        }
    }

    @Override
    int tierBonus(Tier tier) {
        return tier == Tier.REGULAR ? 100 : 0;
    }
}
