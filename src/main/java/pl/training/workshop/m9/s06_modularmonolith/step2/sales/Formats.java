package pl.training.workshop.m9.s06_modularmonolith.step2.sales;

import java.util.Locale;

/** Format kwot ("114.00"). */
public final class Formats {
    private Formats() {
    }

    public static String amount(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
