package pl.training.exercises.m5.ex02_fleet.solution;

import java.math.BigDecimal;

public final class Truck extends Vehicle {

    private static final int SEATS = 2;
    private static final int SERVICE_INTERVAL_KM = 10000;
    private static final int TRAILER_PAYLOAD_KG = 12000;
    private static final BigDecimal COST_PER_KM = new BigDecimal("0.95");
    private static final BigDecimal COST_PER_KM_WITH_TRAILER = new BigDecimal("1.25");

    private final int payloadKg;
    private boolean trailerAttached;

    Truck(String plate, String model, int payloadKg) {
        super(plate, model, SEATS);
        this.payloadKg = payloadKg;
    }

    public void attachTrailer() {
        if (trailerAttached) {
            throw new IllegalStateException("Naczepa juz podpieta: " + getPlate());
        }
        trailerAttached = true;
    }

    public int maxLoadKg() {
        return trailerAttached ? payloadKg + TRAILER_PAYLOAD_KG : payloadKg;
    }

    @Override
    public int serviceIntervalKm() {
        return SERVICE_INTERVAL_KM;
    }

    @Override
    public BigDecimal costPerKm() {
        return trailerAttached ? COST_PER_KM_WITH_TRAILER : COST_PER_KM;
    }

    @Override
    protected String details() {
        String trailer = trailerAttached ? " + naczepa " + TRAILER_PAYLOAD_KG + " kg" : "";
        return ", ladownosc " + payloadKg + " kg" + trailer;
    }
}
