package pl.training.exercises.m5.ex10_shipping_rule.start;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex10_shipping_rule.PalletShipment;

/** Dopłata za rozładunek palety windą. */
public class PalletLiftRule {
    private static final BigDecimal SURCHARGE = new BigDecimal("80.00");

    public BigDecimal surcharge(PalletShipment shipment) {
        return shipment.needsLift() ? SURCHARGE : BigDecimal.ZERO;
    }
}
