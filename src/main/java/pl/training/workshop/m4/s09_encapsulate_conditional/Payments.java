package pl.training.workshop.m4.s09_encapsulate_conditional;

/** Bramka płatności: zwrot całej kwoty zamówienia. Kontrakt sceny - nie zmieniaj. */
public interface Payments {
    void refund(String orderId);
}
