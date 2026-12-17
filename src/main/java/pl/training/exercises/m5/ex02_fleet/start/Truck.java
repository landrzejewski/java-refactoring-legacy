package pl.training.exercises.m5.ex02_fleet.start;

import java.math.BigDecimal;

public class Truck extends Vehicle {

    public Truck(String plate, String model, int payloadKg) {
        super(plate, model, 2, false, 0);
        this.payloadKg = payloadKg;
    }

    @Override
    public void attachTrailer() {
        if (trailerAttached) {
            throw new IllegalStateException("Naczepa juz podpieta: " + getPlate());
        }
        trailerAttached = true;
    }

    @Override
    public int serviceIntervalKm() {
        return 10000;
    }

    @Override
    public BigDecimal costPerKm() {
        return trailerAttached ? new BigDecimal("1.25") : new BigDecimal("0.95");
    }
}
