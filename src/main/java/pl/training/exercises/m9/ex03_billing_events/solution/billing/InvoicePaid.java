package pl.training.exercises.m9.ex03_billing_events.solution.billing;

/**
 * Zdarzenie domenowe rozliczeń: faktura została opłacona. Ma wszystko, czego potrzebują odbiorcy,
 * więc nie muszą o nic dopytywać. Numer faktury służy też jako identyfikator zdarzenia.
 */
public record InvoicePaid(String invoiceId, String email, int amount) {
}
