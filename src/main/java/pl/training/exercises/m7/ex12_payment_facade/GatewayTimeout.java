package pl.training.exercises.m7.ex12_payment_facade;

/** Chwilowa niedostępność operatora: ponowienie zwykle pomaga. Nie zmieniaj. */
public class GatewayTimeout extends RuntimeException {
    public GatewayTimeout(String message) {
        super(message);
    }
}
