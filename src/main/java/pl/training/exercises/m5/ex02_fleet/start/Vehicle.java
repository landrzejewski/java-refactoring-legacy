package pl.training.exercises.m5.ex02_fleet.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Vehicle {

    private final String plate;
    private final String model;
    private final int seats;
    private final boolean electric;
    private final int rangeKm;
    protected int payloadKg;
    protected boolean trailerAttached;

    public Vehicle(String plate, String model, int seats, boolean electric, int rangeKm) {
        this.plate = plate;
        this.model = model;
        this.seats = seats;
        this.electric = electric;
        this.rangeKm = rangeKm;
    }

    public String getPlate() {
        return plate;
    }

    public int serviceIntervalKm() {
        if (electric) {
            return 30000;
        }
        return 15000;
    }

    public BigDecimal costPerKm() {
        if (electric) {
            return new BigDecimal("0.12");
        }
        return new BigDecimal("0.45");
    }

    public BigDecimal tripCost(int distanceKm) {
        BigDecimal cost = costPerKm().multiply(BigDecimal.valueOf(distanceKm));
        if (electric && distanceKm > rangeKm) {
            int chargingStops = (distanceKm - 1) / rangeKm;
            cost = cost.add(new BigDecimal("20.00").multiply(BigDecimal.valueOf(chargingStops)));
        }
        return cost.setScale(2, RoundingMode.HALF_UP);
    }

    public void attachTrailer() {
        throw new UnsupportedOperationException("Tylko ciezarowka moze ciagnac naczepe");
    }

    public int maxLoadKg() {
        if (trailerAttached) {
            return payloadKg + 12000;
        }
        return payloadKg;
    }

    public String describe() {
        String text = plate + " " + model + ", miejsca: " + seats;
        if (electric) {
            text += ", EV zasieg " + rangeKm + " km";
        }
        if (payloadKg > 0) {
            text += ", ladownosc " + payloadKg + " kg";
            if (trailerAttached) {
                text += " + naczepa 12000 kg";
            }
        }
        return text + ", przeglad co " + serviceIntervalKm() + " km";
    }
}
