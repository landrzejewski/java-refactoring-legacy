package pl.training.workshop.m9.s07_aggregate;

/** Zamówienie ma już 20 pozycji. Komunikat należy do zachowania obserwowalnego. */
public class TooManyLines extends RuntimeException {
    public TooManyLines(String orderId) {
        super(String.format("order %s has too many lines", orderId));
    }
}
