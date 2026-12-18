package pl.training.exercises.m5.ex10_shipping_rule.start;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex10_shipping_rule.Shipment;

/** Dopłata paliwowa do każdej przesyłki. */
public class FuelRule {
    private static final BigDecimal SURCHARGE = new BigDecimal("4.00");

    public BigDecimal surcharge(Shipment shipment) {
        return SURCHARGE;
    }
}
