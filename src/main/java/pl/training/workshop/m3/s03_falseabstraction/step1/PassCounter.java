package pl.training.workshop.m3.s03_falseabstraction.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 1: Inline Method. Karnet dostał własną kopię kodu, wciąż z cudzymi flagami: format, poranek
 * i okulary są teraz zmiennymi lokalnymi o stałych wartościach.
 * <p>Po co: widać czarno na białym, że dla karnetu wykonuje się tylko gałąź {@code if (pass)} i
 * mnożenie. Reszta to martwy kod, który usuniemy w kroku 2.
 */
public final class PassCounter {
    public BigDecimal pass(int entries) {
        String format = "2D";
        boolean pass = true;
        boolean morning = false;
        boolean ownGlasses = true;
        BigDecimal unit;
        if (pass) {
            unit = new BigDecimal("20.00");
        } else {
            unit = switch (format) {
                case "IMAX" -> new BigDecimal("40.00");
                case "3D" -> new BigDecimal("32.00");
                default -> new BigDecimal("25.00");
            };
            if (morning) {
                unit = unit.subtract(new BigDecimal("5.00"));
            }
        }
        if (format.equals("3D") && !ownGlasses && !pass) {
            unit = unit.add(new BigDecimal("3.00"));
        }
        return unit.multiply(BigDecimal.valueOf(entries)).setScale(2, RoundingMode.HALF_UP);
    }
}
