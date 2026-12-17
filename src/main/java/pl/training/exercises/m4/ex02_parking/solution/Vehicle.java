package pl.training.exercises.m4.ex02_parking.solution;

import java.math.BigDecimal;

public record Vehicle(String plate, String type, boolean electric) {

    private static final BigDecimal CAR_RATE = new BigDecimal("5.00");
    private static final BigDecimal MOTORCYCLE_RATE = new BigDecimal("2.50");
    private static final BigDecimal VAN_RATE = new BigDecimal("8.00");
    private static final BigDecimal ELECTRIC_FACTOR = new BigDecimal("0.5");

    public BigDecimal hourlyRate() {
        BigDecimal rate = switch (type) {
            case "MOTORCYCLE" -> MOTORCYCLE_RATE;
            case "VAN" -> VAN_RATE;
            default -> CAR_RATE;
        };
        return electric ? rate.multiply(ELECTRIC_FACTOR) : rate;
    }

    public String description() {
        return plate + " (" + type + (electric ? ", elektryczny" : "") + ")";
    }
}
