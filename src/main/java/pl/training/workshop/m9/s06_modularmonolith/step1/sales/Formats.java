package pl.training.workshop.m9.s06_modularmonolith.step1.sales;

import java.util.Locale;

/**
 * Krok 1: format kwot trafił do sprzedaży, bo to ona używa go najczęściej. Przez to powiadomienia i raporty
 * muszą importować sprzedaż.
 */
public final class Formats {
    private Formats() {
    }

    public static String amount(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
