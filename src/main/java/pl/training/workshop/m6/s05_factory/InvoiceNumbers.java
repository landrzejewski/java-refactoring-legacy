package pl.training.workshop.m6.s05_factory;

/** Numeracja faktur. Każde wywołanie zużywa kolejny numer - numer raz pobrany nie wraca do puli. */
public interface InvoiceNumbers {
    String next();
}
