package pl.training.exercises.m6.ex02_carrier_polymorphism.solution;

import java.time.LocalTime;

/** Poczta: w start obsługiwana przez gałęzie „w pozostałych przypadkach” - tu ma jawne reguły. */
record PocztaPolska(String id) implements Carrier {
    @Override
    public int maxParcelWeight() {
        return 20;
    }

    @Override
    public String trackingUrl(String parcelNumber) {
        return "https://emonitoring.poczta.example/?numer=" + parcelNumber;
    }

    @Override
    public LocalTime pickupCutoff() {
        return LocalTime.of(14, 0);
    }
}
