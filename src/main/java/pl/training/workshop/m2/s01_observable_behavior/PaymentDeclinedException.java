package pl.training.workshop.m2.s01_observable_behavior;

/** Bramka odrzuciła obciążenie karty. Nie zmieniaj. */
public class PaymentDeclinedException extends RuntimeException {
    public PaymentDeclinedException(String message) {
        super(message);
    }
}
