package pl.training.exercises.m5.ex10_shipping_rule.start;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex10_shipping_rule.ParcelShipment;

/** Dopłata za paczkę cięższą niż 30 kg. */
public class OversizeParcelRule {
    private static final BigDecimal LIMIT_KG = new BigDecimal("30");
    private static final BigDecimal SURCHARGE = new BigDecimal("25.00");

    public BigDecimal surcharge(ParcelShipment shipment) {
        return shipment.weightKg().compareTo(LIMIT_KG) > 0 ? SURCHARGE : BigDecimal.ZERO;
    }
}
