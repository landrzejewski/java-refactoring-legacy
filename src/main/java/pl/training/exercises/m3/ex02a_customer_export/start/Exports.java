package pl.training.exercises.m3.ex02a_customer_export.start;

import pl.training.exercises.m3.ex02a_customer_export.GdprReport;
import pl.training.exercises.m3.ex02a_customer_export.MarketingExport;

/** Punkt wejścia ćwiczenia: eksporty dla dwóch aktorów. Nie zmieniaj sygnatur. */
public final class Exports {

    private Exports() {
    }

    public static MarketingExport forMarketing() {
        return new CustomerExport();
    }

    public static GdprReport forGdpr() {
        return new CustomerExport();
    }
}
