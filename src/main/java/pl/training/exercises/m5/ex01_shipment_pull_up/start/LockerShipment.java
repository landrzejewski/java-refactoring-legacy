package pl.training.exercises.m5.ex01_shipment_pull_up.start;

import java.math.BigDecimal;

/** Przesyłka do paczkomatu. */
public class LockerShipment extends Shipment {
    private final String trackingNumber;
    private final BigDecimal weightKg;
    private final String code; // kod paczkomatu, np. KRA01M

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LockerShipment(String trackingNumber, BigDecimal weightKg, String code) {
        this.trackingNumber = trackingNumber;
        this.weightKg = weightKg;
        this.code = code;
    }

    @Override
    public String trackingNumber() {
        return trackingNumber;
    }

    @Override
    public BigDecimal weightKg() {
        return weightKg;
    }

    @Override
    public String trackingUrl() {
        return String.format("https://track.shop.pl/%s", trackingNumber);
    }

    @Override
    public String label() {
        return "Paczkomat " + code;
    }
}
