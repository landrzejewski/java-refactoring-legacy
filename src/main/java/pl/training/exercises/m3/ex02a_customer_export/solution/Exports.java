package pl.training.exercises.m3.ex02a_customer_export.solution;

import pl.training.exercises.m3.ex02a_customer_export.GdprReport;
import pl.training.exercises.m3.ex02a_customer_export.MarketingExport;

/** Punkt wejścia ćwiczenia: każdy aktor ma własny moduł. Nie zmieniaj sygnatur. */
public final class Exports {

    private Exports() {
    }

    public static MarketingExport forMarketing() {
        return new MailingListExport();
    }

    public static GdprReport forGdpr() {
        return new DataSubjectRegister();
    }
}
