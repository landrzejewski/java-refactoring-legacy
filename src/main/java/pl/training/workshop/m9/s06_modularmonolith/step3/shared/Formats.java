package pl.training.workshop.m9.s06_modularmonolith.step3.shared;

import java.util.Locale;

/**
 * Krok 3: wspólne jądro (shared kernel): mały kod bez reguł biznesowych, którego może używać każdy moduł.
 * Przeniesienie tej klasy ze sprzedaży usunęło połowę cyklu sprzedaż - powiadomienia. Jądro ma zostać małe:
 * gdy zaczną tu trafiać reguły, wrócą ukryte zależności.
 */
public final class Formats {
    private Formats() {
    }

    public static String amount(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
