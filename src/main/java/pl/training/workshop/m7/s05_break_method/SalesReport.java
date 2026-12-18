package pl.training.workshop.m7.s05_break_method;

import java.util.List;

/** Kontrakt sceny: raport sprzedaży jako tekst. Implementuje go {@code SalesSummaryReport} w każdym wariancie. */
public interface SalesReport {
    String build(List<SaleEntry> entries);
}
