package pl.training.workshop.m6.s11_command;

/** Odbiorca (Receiver): wystawianie faktur. Zwraca numer faktury. */
public interface Invoices {
    String issue(String orderId);
}
