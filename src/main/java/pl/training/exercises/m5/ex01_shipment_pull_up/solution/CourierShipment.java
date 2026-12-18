package pl.training.exercises.m5.ex01_shipment_pull_up.solution;

import java.math.BigDecimal;

/** Przesyłka kurierska. Pole {@code code} zostaje tutaj: w każdym rodzaju przesyłki znaczy co innego. */
public class CourierShipment extends Shipment {
    private final String code; // numer listu przewozowego firmy kurierskiej

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CourierShipment(String trackingNumber, BigDecimal weightKg, String code) {
        super(trackingNumber, weightKg);
        this.code = code;
    }

    @Override
    public String label() {
        return "Kurier, list przewozowy " + code;
    }
}
