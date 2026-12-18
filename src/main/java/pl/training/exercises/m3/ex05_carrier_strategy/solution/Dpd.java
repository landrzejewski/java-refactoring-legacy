package pl.training.exercises.m3.ex05_carrier_strategy.solution;

import java.math.BigDecimal;

final class Dpd implements Carrier {
    @Override
    public BigDecimal maxWeightKg() {
        return new BigDecimal("31.5");
    }

    @Override
    public BigDecimal price(BigDecimal weightKg) {
        return weightKg.compareTo(BigDecimal.TEN) > 0 ? new BigDecimal("25.99") : new BigDecimal("15.99");
    }

    @Override
    public String trackingUrl(String waybill) {
        return "https://tracktrace.dpd.com.pl/parcelDetails?p1=" + waybill;
    }
}
