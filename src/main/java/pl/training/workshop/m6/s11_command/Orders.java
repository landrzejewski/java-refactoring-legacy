package pl.training.workshop.m6.s11_command;

/** Odbiorca (Receiver): zamówienia sklepu. */
public interface Orders {
    /** Tworzy zamówienie i zwraca jego numer, np. {@code ZAM-1}. */
    String create(String customer, String sku, int quantity);

    /** Etap zamówienia ({@code NEW}, {@code PAID}, {@code SHIPPED}, {@code CANCELLED}) albo {@code null}, gdy go nie ma. */
    String status(String orderId);

    void cancel(String orderId);
}
