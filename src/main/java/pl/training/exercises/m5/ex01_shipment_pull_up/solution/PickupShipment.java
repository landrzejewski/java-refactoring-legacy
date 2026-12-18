package pl.training.exercises.m5.ex01_shipment_pull_up.solution;

import java.math.BigDecimal;

/** Odbiór osobisty w sklepie. Pole {@code code} zostaje tutaj: w każdym rodzaju przesyłki znaczy co innego. */
public class PickupShipment extends Shipment {
    private final String code; // PIN, który klient podaje przy odbiorze

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PickupShipment(String trackingNumber, BigDecimal weightKg, String code) {
        super(trackingNumber, weightKg);
        this.code = code;
    }

    /** Adres śledzenia różni się od wspólnego jednym parametrem - nadpisanie rozszerza wersję bazową. */
    @Override
    public String trackingUrl() {
        return super.trackingUrl() + "?pickup";
    }

    @Override
    public String label() {
        return "Odbiór osobisty, PIN " + code;
    }
}
