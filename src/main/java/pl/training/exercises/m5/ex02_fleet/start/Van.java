package pl.training.exercises.m5.ex02_fleet.start;

import java.math.BigDecimal;

public class Van extends Vehicle {

    public Van(String plate, String model) {
        super(plate, model, 3, false, 0);
    }

    @Override
    public BigDecimal costPerKm() {
        return super.costPerKm();
    }

    @Override
    public String describe() {
        return super.describe();
    }
}
