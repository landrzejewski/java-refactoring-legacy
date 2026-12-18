package pl.training.workshop.m5.s08_constructor_call;

/**
 * Kontrakt sceny: wiadomość e-mail do klienta. Implementują go {@code OrderShippedEmail} i
 * {@code OrderCancelledEmail} każdego wariantu (konstruktory {@code OrderShippedEmail(recipient, orderNumber,
 * trackingNumber)} i {@code OrderCancelledEmail(recipient, orderNumber, reason)} - nie zmieniaj sygnatur).
 */
public interface CustomerMessage {
    String recipient();

    String subject();

    String body();
}
