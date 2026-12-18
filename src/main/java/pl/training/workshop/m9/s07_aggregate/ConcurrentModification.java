package pl.training.workshop.m9.s07_aggregate;

/** Ktoś zapisał zamówienie po tym, jak je wczytaliśmy (blokada optymistyczna, slajd 9.7). Komunikat należy do zachowania obserwowalnego. */
public class ConcurrentModification extends RuntimeException {
    public ConcurrentModification(String orderId) {
        super(String.format("order %s was modified concurrently", orderId));
    }
}
