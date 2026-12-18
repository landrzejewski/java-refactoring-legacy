package pl.training.exercises.m2.ex06_shipping_fee_mutants;

import java.math.BigDecimal;
import java.util.List;

/** Pięć mutantów kodu start do zabicia i jeden równoważny do rozpoznania. Każdy różni się jedną zmianą. */
final class ShippingFeeMutants {
    record Mutant(String change, ShippingFees fees) {
    }

    private ShippingFeeMutants() {
    }

    private static final BigDecimal FREE_FROM = new BigDecimal("200.00");

    static final List<Mutant> TO_KILL = List.of(
            new Mutant("M1: >= 200 zamienione na > 200", (value, kg) -> {
                if (value.compareTo(FREE_FROM) > 0) { return new BigDecimal("0.00"); }
                if (kg <= 5) { return new BigDecimal("14.99"); }
                if (kg <= 20) { return new BigDecimal("24.99"); }
                return new BigDecimal("49.99");
            }),
            new Mutant("M2: <= 5 zamienione na < 5", (value, kg) -> {
                if (value.compareTo(FREE_FROM) >= 0) { return new BigDecimal("0.00"); }
                if (kg < 5) { return new BigDecimal("14.99"); }
                if (kg <= 20) { return new BigDecimal("24.99"); }
                return new BigDecimal("49.99");
            }),
            new Mutant("M3: <= 20 zamienione na < 20", (value, kg) -> {
                if (value.compareTo(FREE_FROM) >= 0) { return new BigDecimal("0.00"); }
                if (kg <= 5) { return new BigDecimal("14.99"); }
                if (kg < 20) { return new BigDecimal("24.99"); }
                return new BigDecimal("49.99");
            }),
            new Mutant("M4: zwracane 24.99 zastąpione 14.99", (value, kg) -> {
                if (value.compareTo(FREE_FROM) >= 0) { return new BigDecimal("0.00"); }
                if (kg <= 5) { return new BigDecimal("14.99"); }
                if (kg <= 20) { return new BigDecimal("14.99"); }
                return new BigDecimal("49.99");
            }),
            new Mutant("M5: usunięty warunek darmowej dostawy", (value, kg) -> {
                if (kg <= 5) { return new BigDecimal("14.99"); }
                if (kg <= 20) { return new BigDecimal("24.99"); }
                return new BigDecimal("49.99");
            }));

    /** Wynik {@code compareTo} to {@code int}, a dla liczb całkowitych {@code >= 0} i {@code > -1} to ten sam warunek. */
    static final Mutant EQUIVALENT = new Mutant(">= 0 zamienione na > -1 (równoważny)", (value, kg) -> {
        if (value.compareTo(FREE_FROM) > -1) { return new BigDecimal("0.00"); }
        if (kg <= 5) { return new BigDecimal("14.99"); }
        if (kg <= 20) { return new BigDecimal("24.99"); }
        return new BigDecimal("49.99");
    });
}
