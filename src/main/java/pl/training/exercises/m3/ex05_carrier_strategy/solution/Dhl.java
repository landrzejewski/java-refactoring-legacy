package pl.training.exercises.m3.ex05_carrier_strategy.solution;

import java.math.BigDecimal;

/** Nowy przewoźnik (nowa funkcja, nie refaktoryzacja): jedna klasa i jedna linia w mapie {@code Shipping}. */
final class Dhl implements Carrier {
    @Override
    public BigDecimal maxWeightKg() {
        return new BigDecimal("31.5");
    }

    @Override
    public BigDecimal price(BigDecimal weightKg) {
        return new BigDecimal("18.49");
    }

    @Override
    public String trackingUrl(String waybill) {
        return "https://www.dhl.com/pl-pl/home/sledzenie.html?tracking-id=" + waybill;
    }
}
