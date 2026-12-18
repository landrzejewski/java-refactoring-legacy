package pl.training.exercises.m5.ex01_shipment_pull_up.solution;

import java.math.BigDecimal;

/** Przesyłka do paczkomatu. Pole {@code code} zostaje tutaj: w każdym rodzaju przesyłki znaczy co innego. */
public class LockerShipment extends Shipment {
    private final String code; // kod paczkomatu, np. KRA01M

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LockerShipment(String trackingNumber, BigDecimal weightKg, String code) {
        super(trackingNumber, weightKg);
        this.code = code;
    }

    @Override
    public String label() {
        return "Paczkomat " + code;
    }
}
