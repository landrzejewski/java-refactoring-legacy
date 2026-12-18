package pl.training.workshop.m3.s03_cohesion_coupling;

/** Brak towaru w wybranym magazynie. Kontrakt sceny - nie zmieniaj. */
public class InsufficientStock extends RuntimeException {
    public InsufficientStock(String sku, int available, int requested) {
        super("insufficient stock for " + sku + ": available " + available + ", requested " + requested);
    }
}
