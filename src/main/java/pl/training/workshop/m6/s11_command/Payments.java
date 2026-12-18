package pl.training.workshop.m6.s11_command;

/** Odbiorca (Receiver): zwroty płatności. */
public interface Payments {
    void refund(String orderId);
}
