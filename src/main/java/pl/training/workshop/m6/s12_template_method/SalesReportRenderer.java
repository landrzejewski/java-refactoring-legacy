package pl.training.workshop.m6.s12_template_method;

import java.util.List;

/**
 * Kontrakt sceny: raport sprzedaży w dowolnym formacie. Testy rozmawiają przez niego z każdym wariantem.
 * Nie zmieniaj go - refaktoryzacja dzieje się w {@code SalesReport} i jego podklasach w pakietach wariantów.
 */
public interface SalesReportRenderer {
    String render(List<Sale> sales);
}
