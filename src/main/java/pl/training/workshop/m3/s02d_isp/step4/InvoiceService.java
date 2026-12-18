package pl.training.workshop.m3.s02d_isp.step4;

/**
 * Po kroku 4 żaden klient nie zależy od tego interfejsu - zostaje jako typ implementacji, która pełni trzy
 * role. Można go usunąć osobnym krokiem, gdy {@code InvoiceRegistry} zacznie implementować role wprost.
 */
public interface InvoiceService extends InvoiceIssuing, Receivables, RevenueReport {
}
