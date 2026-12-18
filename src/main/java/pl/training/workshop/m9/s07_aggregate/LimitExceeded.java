package pl.training.workshop.m9.s07_aggregate;

/** Wartość zamówienia przekroczyłaby zatwierdzony limit. Komunikat należy do zachowania obserwowalnego. */
public class LimitExceeded extends RuntimeException {
    public LimitExceeded(String orderId) {
        super(String.format("order %s exceeds its approved limit", orderId));
    }
}
