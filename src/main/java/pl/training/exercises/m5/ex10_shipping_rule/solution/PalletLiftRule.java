package pl.training.exercises.m5.ex10_shipping_rule.solution;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex10_shipping_rule.PalletShipment;

/** Dopłata za rozładunek palety windą. */
public class PalletLiftRule implements ShippingRule<PalletShipment> {
    private static final BigDecimal SURCHARGE = new BigDecimal("80.00");

    @Override
    public Class<PalletShipment> supportedType() {
        return PalletShipment.class;
    }

    @Override
    public BigDecimal surcharge(PalletShipment shipment) {
        return shipment.needsLift() ? SURCHARGE : BigDecimal.ZERO;
    }
}
