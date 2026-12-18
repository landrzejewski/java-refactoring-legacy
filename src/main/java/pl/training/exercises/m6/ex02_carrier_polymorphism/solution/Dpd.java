package pl.training.exercises.m6.ex02_carrier_polymorphism.solution;

import java.time.LocalTime;

/** DPD: jedyny przewoźnik, który potrzebuje numeru konta klienta. */
record Dpd(String id, String account) implements Carrier {
    @Override
    public int maxParcelWeight() {
        return 31;
    }

    @Override
    public String trackingUrl(String parcelNumber) {
        return "https://tracking.dpd.example/" + account + "/" + parcelNumber;
    }

    @Override
    public LocalTime pickupCutoff() {
        return LocalTime.of(16, 0);
    }
}
