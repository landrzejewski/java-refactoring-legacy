package pl.training.exercises.m5.ex01_shipment_pull_up.start;

import java.math.BigDecimal;

/** Odbiór osobisty w sklepie. */
public class PickupShipment extends Shipment {
    private final String trackingNumber;
    private final BigDecimal weightKg;
    private final String code; // PIN, który klient podaje przy odbiorze

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PickupShipment(String trackingNumber, BigDecimal weightKg, String code) {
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
        StringBuilder url = new StringBuilder("https://track.shop.pl/");
        url.append(trackingNumber);
        url.append("?pickup");
        return url.toString();
    }

    @Override
    public String label() {
        return "Odbiór osobisty, PIN " + code;
    }
}
