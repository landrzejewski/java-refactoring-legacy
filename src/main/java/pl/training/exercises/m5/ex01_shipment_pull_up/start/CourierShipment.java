package pl.training.exercises.m5.ex01_shipment_pull_up.start;

import java.math.BigDecimal;

/** Przesyłka kurierska. */
public class CourierShipment extends Shipment {
    private final String trackingNumber;
    private final BigDecimal weightKg;
    private final String code; // numer listu przewozowego firmy kurierskiej

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CourierShipment(String trackingNumber, BigDecimal weightKg, String code) {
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
        return "https://track.shop.pl/" + trackingNumber;
    }

    @Override
    public String label() {
        return "Kurier, list przewozowy " + code;
    }
}
