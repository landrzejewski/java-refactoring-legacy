package pl.training.workshop.m7.s07_arrowhead;

/**
 * Zamówienie widziane przez dział zwrotów: czy opłacone i ile groszy z zapłaty zostało do zwrotu.
 * Wspólne dla wariantów - nie zmieniaj.
 */
public final class Order {
    private final String id;
    private final boolean paid;
    private long paidAmount;

    public Order(String id, boolean paid, long paidAmount) {
        this.id = id;
        this.paid = paid;
        this.paidAmount = paidAmount;
    }

    public String id() {
        return id;
    }

    public boolean isPaid() {
        return paid;
    }

    /** Kwota w groszach, którą można jeszcze zwrócić. */
    public long paidAmount() {
        return paidAmount;
    }

    public void refund(long amount) {
        paidAmount -= amount;
    }
}
