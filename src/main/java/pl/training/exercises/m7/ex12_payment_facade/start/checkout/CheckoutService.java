package pl.training.exercises.m7.ex12_payment_facade.start.checkout;

import java.math.BigDecimal;

import pl.training.exercises.m7.ex12_payment_facade.GatewayTimeout;
import pl.training.exercises.m7.ex12_payment_facade.start.payments.PaymentFacade;

/** Opłacenie zamówienia przy kasie. Nie zmieniaj konstruktora ani sygnatury {@code pay}. */
public class CheckoutService {
    private final PaymentFacade payments;

    public CheckoutService(PaymentFacade payments) {
        this.payments = payments;
    }

    /** Zwraca identyfikator autoryzacji albo {@code "FAILED"}, gdy operator nie odpowiedział. */
    public String pay(String orderId, BigDecimal amount) {
        String authorization;
        try {
            authorization = payments.authorize(orderId, amount);
        } catch (GatewayTimeout e) {
            return "FAILED";
        }
        payments.gateway().capture(authorization);
        return authorization;
    }
}
