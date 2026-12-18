package pl.training.exercises.m6.ex02_carrier_polymorphism.solution;

import java.time.LocalTime;

/** InPost. */
record InPost(String id) implements Carrier {
    @Override
    public int maxParcelWeight() {
        return 25;
    }

    @Override
    public String trackingUrl(String parcelNumber) {
        return "https://inpost.example/sledzenie?number=" + parcelNumber;
    }

    @Override
    public LocalTime pickupCutoff() {
        return LocalTime.of(18, 30);
    }
}
