package pl.training.workshop.m8.s01a_branch_by_abstraction.step3;

import java.math.BigDecimal;
import java.util.List;

/**
 * Nowy cennik przewoźnika (od 2027 r.), od początku w {@link BigDecimal} i jako tabela progów.
 * Powstaje obok starego, w głównej gałęzi, ale do przełączenia nikt go nie używa.
 */
final class RulesShippingFee implements ShippingFeeCalculator {
    private static final BigDecimal FREE_FROM = new BigDecimal("250.00");
    private static final List<Tier> TIERS = List.of(
            new Tier(2_000, new BigDecimal("11.99")),
            new Tier(10_000, new BigDecimal("16.99")));
    private static final BigDecimal PER_STARTED_KG_ABOVE_LAST_TIER = new BigDecimal("3.00");
    private static final BigDecimal EXPRESS = new BigDecimal("24.90");

    @Override
    public BigDecimal feeFor(Shipment shipment) {
        BigDecimal base = shipment.goodsValue().compareTo(FREE_FROM) >= 0
                ? new BigDecimal("0.00")
                : byWeight(shipment.weightGrams());
        return shipment.express() ? base.add(EXPRESS) : base;
    }

    private static BigDecimal byWeight(int grams) {
        for (Tier tier : TIERS) {
            if (grams <= tier.maxGrams()) {
                return tier.price();
            }
        }
        Tier last = TIERS.getLast();
        int startedKg = (grams - last.maxGrams() + 999) / 1000;
        return last.price().add(PER_STARTED_KG_ABOVE_LAST_TIER.multiply(BigDecimal.valueOf(startedKg)));
    }

    private record Tier(int maxGrams, BigDecimal price) {
    }
}
