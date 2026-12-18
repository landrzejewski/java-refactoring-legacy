package pl.training.exercises.m5.ex01_shipment_pull_up.solution;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex01_shipment_pull_up.ShipmentView;

/**
 * Klasa bazowa przesyłek. Numer śledzenia i waga mają to samo znaczenie we wszystkich podklasach, więc są tu
 * jako pola prywatne ustawiane przez {@code super(...)}. Adres śledzenia jest wspólny dla kuriera i paczkomatu;
 * odbiór osobisty go rozszerza.
 */
public abstract class Shipment implements ShipmentView {
    private final String trackingNumber;
    private final BigDecimal weightKg;

    protected Shipment(String trackingNumber, BigDecimal weightKg) {
        this.trackingNumber = trackingNumber;
        this.weightKg = weightKg;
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
}
