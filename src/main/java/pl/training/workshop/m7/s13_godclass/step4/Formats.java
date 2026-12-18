package pl.training.workshop.m7.s13_godclass.step4;

import java.util.Locale;

/**
 * Format kwot ("114.00", Locale.ROOT) - jeden właściciel (krok 2).
 *
 * Potrzebują go i CinemaManager, i NotificationService. Wspólna metoda zamiast dwóch kopii
 * String.format, żeby format w mailu i w wyniku cancel() nie mógł się rozjechać.
 */
final class Formats {
    private Formats() {
    }

    static String amount(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
