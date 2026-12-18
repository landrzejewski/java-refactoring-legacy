package pl.training.workshop.m9.s06_modularmonolith.step2.sales;

import java.util.Locale;

/** Krok 2: bez zmian. Przez tę klasę powiadomienia i raporty nadal importują sprzedaż. */
public final class Formats {
    private Formats() {
    }

    public static String amount(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
