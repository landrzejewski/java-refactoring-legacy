package pl.training.exercises.m6.ex01_promotion_strategy.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Jedno miejsce wyboru strategii kampanii. Brak kodu to osobna strategia „bez rabatu”, sprawdzana przed
 * {@code switch}: {@code switch} na {@code null} zgłosiłby {@link NullPointerException}, czego start nie robił.
 */
final class Campaigns {
    private static final CampaignPolicy NO_CAMPAIGN = order -> BigDecimal.ZERO;
    private static final CampaignPolicy BLACK_FRIDAY =
            new CappedPercentage(new BigDecimal("0.20"), new BigDecimal("200.00"));
    private static final CampaignPolicy NEWSLETTER =
            new AmountAboveMinimum(new BigDecimal("100.00"), new BigDecimal("15.00"));
    private static final CampaignPolicy FIRST_ORDER = order -> order.previousOrders() == 0
            ? order.total().multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

    private Campaigns() {
    }

    static CampaignPolicy forCode(String campaignCode) {
        if (campaignCode == null || campaignCode.isBlank()) {
            return NO_CAMPAIGN;
        }
        return switch (campaignCode) {
            case "BLACK_FRIDAY" -> BLACK_FRIDAY;
            case "NEWSLETTER" -> NEWSLETTER;
            case "FIRST_ORDER" -> FIRST_ORDER;
            default -> throw new IllegalArgumentException("unknown campaign: " + campaignCode);
        };
    }
}
