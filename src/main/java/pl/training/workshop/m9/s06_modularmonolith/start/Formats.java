package pl.training.workshop.m9.s06_modularmonolith.start;

import java.util.Locale;

/** Format kwot ("114.00"). Używają go fasada, powiadomienia i raporty. */
final class Formats {
    private Formats() {
    }

    static String amount(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
