package pl.training.exercises.m3.ex05_carrier_strategy.solution;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.exercises.m3.ex05_carrier_strategy.CarrierDesk;

/** Rozwiązanie: przewoźnik to obiekt; nazwa zamienia się w obiekt w jednym miejscu. Kontrola wagi wspólna. */
public final class Shipping implements CarrierDesk {
    private final Map<String, Carrier> carriers = Map.of(
            "DPD", new Dpd(),
            "INPOST", new InPost(),
            "DHL", new Dhl());

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Shipping() {
    }

    @Override
    public BigDecimal quote(String carrier, BigDecimal weightKg) {
        Carrier chosen = carrier(carrier);
        if (weightKg.compareTo(chosen.maxWeightKg()) > 0) {
            throw new IllegalArgumentException("parcel too heavy for " + carrier + ": " + weightKg + " > " + chosen.maxWeightKg());
        }
        return chosen.price(weightKg);
    }

    @Override
    public String trackingUrl(String carrier, String waybill) {
        return carrier(carrier).trackingUrl(waybill);
    }

    private Carrier carrier(String name) {
        Carrier carrier = carriers.get(name);
        if (carrier == null) {
            throw new IllegalArgumentException("unknown carrier: " + name);
        }
        return carrier;
    }
}
