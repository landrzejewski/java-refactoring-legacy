package pl.training.workshop.m9.s06_modularmonolith.step4.shared;

import java.util.Locale;

/** Wspólne jądro: format kwot bez reguł biznesowych. Bez zmian względem kroku 3. */
public final class Formats {
    private Formats() {
    }

    public static String amount(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
