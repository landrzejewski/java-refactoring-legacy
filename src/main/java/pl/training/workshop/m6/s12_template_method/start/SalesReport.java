package pl.training.workshop.m6.s12_template_method.start;

import pl.training.workshop.m6.s12_template_method.SalesReportRenderer;

/**
 * Start: wspólna nadklasa raportów istnieje, ale jest pusta. Każda podklasa ma własną, pełną kopię
 * algorytmu: sortowanie, nagłówek, wiersze, suma (slajd 6.12, „Ten sam algorytm w kilku podklasach”).
 */
public abstract class SalesReport implements SalesReportRenderer {
}
