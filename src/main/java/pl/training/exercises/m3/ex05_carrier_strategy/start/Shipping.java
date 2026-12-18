package pl.training.exercises.m3.ex05_carrier_strategy.start;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex05_carrier_strategy.CarrierDesk;

/** Start: wiedza o przewoźnikach w dwóch instrukcjach switch. Za tydzień dochodzi trzeci przewoźnik: DHL. */
public final class Shipping implements CarrierDesk {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Shipping() {
    }

    @Override
    public BigDecimal quote(String carrier, BigDecimal weightKg) {
        switch (carrier) {
            case "DPD":
                if (weightKg.compareTo(new BigDecimal("31.5")) > 0) {
                    throw new IllegalArgumentException("parcel too heavy for DPD: " + weightKg + " > 31.5");
                }
                return weightKg.compareTo(BigDecimal.TEN) > 0 ? new BigDecimal("25.99") : new BigDecimal("15.99");
            case "INPOST":
                if (weightKg.compareTo(new BigDecimal("25")) > 0) {
                    throw new IllegalArgumentException("parcel too heavy for INPOST: " + weightKg + " > 25");
                }
                return new BigDecimal("12.99");
            default:
                throw new IllegalArgumentException("unknown carrier: " + carrier);
        }
    }

    @Override
    public String trackingUrl(String carrier, String waybill) {
        switch (carrier) {
            case "DPD":
                return "https://tracktrace.dpd.com.pl/parcelDetails?p1=" + waybill;
            case "INPOST":
                return "https://inpost.pl/sledzenie-przesylek?number=" + waybill;
            default:
                throw new IllegalArgumentException("unknown carrier: " + carrier);
        }
    }
}
