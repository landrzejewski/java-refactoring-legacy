package pl.training.workshop.m6.s17_pattern_cost.step3;

import java.math.BigDecimal;

import pl.training.workshop.m6.s17_pattern_cost.Tier;

/**
 * Krok 3 (Collapse Hierarchy, punkt 5.6): abstrakcyjny procesor i jego jedyna podklasa to jedna klasa.
 *
 * <p>Przy scalaniu zostaje wersja NADPISANA w podklasie ({@code tierBonus} z bonusem 100 dla REGULAR),
 * a nie domyślny hak z klasy bazowej, który zwracał 0. Pilnuje tego test {@code regularGetsTierBonus}.
 */
final class LoyaltyPointsProcessor {
    private final PointsStrategy strategy;

    LoyaltyPointsProcessor(PointsStrategy strategy) {
        this.strategy = strategy;
    }

    int forOrder(Tier tier, BigDecimal total) {
        return strategy.points(total) * multiplier(tier);
    }

    int forReturn(Tier tier, BigDecimal refund) {
        return -strategy.points(refund) * multiplier(tier);
    }

    int tierBonus(Tier tier) {
        return tier == Tier.REGULAR ? 100 : 0;
    }

    private int multiplier(Tier tier) {
        switch (tier) {
            case REGULAR:
                return 2; // stały klient: punkty podwójnie
            default:
                return 1;
        }
    }
}
