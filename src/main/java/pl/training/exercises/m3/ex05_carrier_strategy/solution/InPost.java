package pl.training.exercises.m3.ex05_carrier_strategy.solution;

import java.math.BigDecimal;

final class InPost implements Carrier {
    @Override
    public BigDecimal maxWeightKg() {
        return new BigDecimal("25");
    }

    @Override
    public BigDecimal price(BigDecimal weightKg) {
        return new BigDecimal("12.99");
    }

    @Override
    public String trackingUrl(String waybill) {
        return "https://inpost.pl/sledzenie-przesylek?number=" + waybill;
    }
}
