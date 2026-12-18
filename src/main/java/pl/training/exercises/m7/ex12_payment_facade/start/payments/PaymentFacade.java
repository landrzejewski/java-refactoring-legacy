package pl.training.exercises.m7.ex12_payment_facade.start.payments;

import java.math.BigDecimal;

import pl.training.exercises.m7.ex12_payment_facade.GatewayTimeout;
import pl.training.exercises.m7.ex12_payment_facade.PaymentGateway;

/**
 * Wejście do modułu płatności. Dwie z trzech operacji tylko przekazują wywołanie do operatora, więc klasa wygląda
 * jak pośrednik (slajd 7.12). Do tego udostępnia sam operator przez {@code gateway()}, a część klientów z tego
 * korzysta. Nie zmieniaj konstruktora - używają go testy.
 */
public class PaymentFacade {
    private static final int ATTEMPTS = 3;

    private final PaymentGateway gateway;

    public PaymentFacade(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    /** Autoryzacja z ponowieniem: operator bywa przeciążony, trzy próby to uzgodniona z nim polityka. */
    public String authorize(String orderId, BigDecimal amount) {
        GatewayTimeout last = null;
        for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
            try {
                return gateway.authorize(orderId, amount);
            } catch (GatewayTimeout e) {
                last = e;
            }
        }
        throw last;
    }

    public void capture(String authorizationId) {
        gateway.capture(authorizationId);
    }

    public String status(String authorizationId) {
        return gateway.status(authorizationId);
    }

    /** „Na chwilę, dla wygody” - od tego dnia klienci sięgają do wnętrza modułu. */
    public PaymentGateway gateway() {
        return gateway;
    }
}
