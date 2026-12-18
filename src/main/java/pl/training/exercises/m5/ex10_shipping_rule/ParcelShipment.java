package pl.training.exercises.m5.ex10_shipping_rule;

import java.math.BigDecimal;

/** Paczka o podanej wadze w kilogramach. Nie zmieniaj jej. */
public final class ParcelShipment extends Shipment {
    private final BigDecimal weightKg;

    public ParcelShipment(String number, BigDecimal weightKg) {
        super(number);
        this.weightKg = weightKg;
    }

    public BigDecimal weightKg() {
        return weightKg;
    }
}
