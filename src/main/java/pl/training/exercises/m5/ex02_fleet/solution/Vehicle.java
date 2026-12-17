package pl.training.exercises.m5.ex02_fleet.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

public sealed class Vehicle permits ElectricCar, Truck {

    static final int CAR_SEATS = 5;
    private static final int VAN_SEATS = 3;
    private static final int SERVICE_INTERVAL_KM = 15000;
    private static final BigDecimal COST_PER_KM = new BigDecimal("0.45");

    private final String plate;
    private final String model;
    private final int seats;

    Vehicle(String plate, String model, int seats) {
        this.plate = plate;
        this.model = model;
        this.seats = seats;
    }

    public static Vehicle car(String plate, String model) {
        return new Vehicle(plate, model, CAR_SEATS);
    }

    public static Vehicle van(String plate, String model) {
        return new Vehicle(plate, model, VAN_SEATS);
    }

    public static ElectricCar electricCar(String plate, String model, int rangeKm) {
        return new ElectricCar(plate, model, rangeKm);
    }

    public static Truck truck(String plate, String model, int payloadKg) {
        return new Truck(plate, model, payloadKg);
    }

    public final String getPlate() {
        return plate;
    }

    public int serviceIntervalKm() {
        return SERVICE_INTERVAL_KM;
    }

    public BigDecimal costPerKm() {
        return COST_PER_KM;
    }

    public BigDecimal tripCost(int distanceKm) {
        return costPerKm().multiply(BigDecimal.valueOf(distanceKm)).setScale(2, RoundingMode.HALF_UP);
    }

    protected String details() {
        return "";
    }

    public final String describe() {
        return plate + " " + model + ", miejsca: " + seats + details()
                + ", przeglad co " + serviceIntervalKm() + " km";
    }
}
