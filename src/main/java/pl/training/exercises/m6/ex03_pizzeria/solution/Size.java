package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.math.BigDecimal;

enum Size {
    S("26 cm", "-5.00"), M("32 cm", "0.00"), L("40 cm", "8.00");

    private final String label;
    private final BigDecimal surchargeToMedium;

    Size(String label, String surchargeToMedium) {
        this.label = label;
        this.surchargeToMedium = new BigDecimal(surchargeToMedium);
    }

    static Size fromCode(String code) {
        for (Size size : values()) {
            if (size.name().equals(code)) {
                return size;
            }
        }
        throw new IllegalArgumentException("Nieznany rozmiar: " + code);
    }

    String label() {
        return label;
    }

    BigDecimal priceFrom(BigDecimal mediumPrice) {
        return mediumPrice.add(surchargeToMedium);
    }
}
