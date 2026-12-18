package pl.training.workshop.m8.s01c_parallel_run;

/**
 * Kontrakt sceny: wycena koszyka. Nie zmieniaj. Punkt wejścia wariantu:
 * {@code QuoteApplication.create(QuoteStore store, Mailer mailer, Clock clock, ShadowReport report)}.
 */
public interface Quotes {
    QuoteResponse quote(Cart cart);
}
