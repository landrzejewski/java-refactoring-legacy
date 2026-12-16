package pl.training.workshop.m9.s06_modularmonolith.step3.shared;

import java.util.Locale;

/** Format kwot ("114.00"). Wspólne jądro: mały kod bez reguł biznesowych, którego może używać każdy moduł. */
public final class Formats {
    private Formats() {
    }

    public static String amount(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
