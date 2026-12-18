package pl.training.exercises.m5.ex10_shipping_rule.solution;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex10_shipping_rule.Shipment;

/** Dopłata paliwowa do każdej przesyłki. {@code ShippingRule<Shipment>} nie potrzebuje metody pomostowej. */
public class FuelRule implements ShippingRule<Shipment> {
    private static final BigDecimal SURCHARGE = new BigDecimal("4.00");

    @Override
    public Class<Shipment> supportedType() {
        return Shipment.class;
    }

    @Override
    public BigDecimal surcharge(Shipment shipment) {
        return SURCHARGE;
    }
}
