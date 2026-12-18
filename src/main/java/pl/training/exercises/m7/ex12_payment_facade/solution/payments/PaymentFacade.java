package pl.training.exercises.m7.ex12_payment_facade.solution.payments;

import java.math.BigDecimal;

import pl.training.exercises.m7.ex12_payment_facade.GatewayTimeout;
import pl.training.exercises.m7.ex12_payment_facade.PaymentGateway;

/**
 * Wejście do modułu płatności. Rozwiązanie: fasada zostaje, choć dwie operacje przekazują wywołanie 1:1.
 * <ul>
 *   <li>{@code authorize} ponawia wywołanie - to zadanie, które zniknęłoby po usunięciu pośrednika;</li>
 *   <li>klasa jest granicą modułu płatności (punkt 9.3): klienci nie powinni znać operatora ani jego interfejsu;</li>
 *   <li>{@code gateway()} usunięte - przeciek wnętrza modułu, a nie potrzebny klientom element fasady.</li>
 * </ul>
 * Nie zmieniaj konstruktora - używają go testy.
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
}
