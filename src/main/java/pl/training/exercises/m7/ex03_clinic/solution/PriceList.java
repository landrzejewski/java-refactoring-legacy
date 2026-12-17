package pl.training.exercises.m7.ex03_clinic.solution;

import java.math.BigDecimal;

/** Cennik wizyt według specjalizacji. Ten sam dla pacjenta płacącego i dla NFZ. */
public final class PriceList {

    private PriceList() {
    }

    public static BigDecimal priceOf(String specialty) {
        return switch (specialty) {
            case "INTERNIST" -> new BigDecimal("150.00");
            case "CARDIOLOGIST" -> new BigDecimal("250.00");
            case "DERMATOLOGIST" -> new BigDecimal("200.00");
            default -> new BigDecimal("180.00");
        };
    }
}
