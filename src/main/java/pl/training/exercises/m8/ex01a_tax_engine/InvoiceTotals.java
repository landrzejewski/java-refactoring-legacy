package pl.training.exercises.m8.ex01a_tax_engine;

/** Podsumowanie faktury: netto, VAT i brutto. */
public record InvoiceTotals(Money net, Money tax, Money gross) {
}
