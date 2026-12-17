package pl.training.exercises.m5.ex02_fleet.solution;

import java.math.BigDecimal;

public final class ElectricCar extends Vehicle {

    private static final int SERVICE_INTERVAL_KM = 30000;
    private static final BigDecimal COST_PER_KM = new BigDecimal("0.12");
    private static final BigDecimal CHARGING_STOP_FEE = new BigDecimal("20.00");

    private final int rangeKm;

    ElectricCar(String plate, String model, int rangeKm) {
        super(plate, model, CAR_SEATS);
        this.rangeKm = rangeKm;
    }

    @Override
    public int serviceIntervalKm() {
        return SERVICE_INTERVAL_KM;
    }

    @Override
    public BigDecimal costPerKm() {
        return COST_PER_KM;
    }

    @Override
    public BigDecimal tripCost(int distanceKm) {
        return super.tripCost(distanceKm).add(CHARGING_STOP_FEE.multiply(BigDecimal.valueOf(chargingStops(distanceKm))));
    }

    private int chargingStops(int distanceKm) {
        return (distanceKm - 1) / rangeKm;
    }

    @Override
    protected String details() {
        return ", EV zasieg " + rangeKm + " km";
    }
}
