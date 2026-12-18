package pl.training.exercises.m7.ex12_payment_facade;

import java.math.BigDecimal;

/** Zewnętrzny operator płatności. Przy przeciążeniu zgłasza {@link GatewayTimeout}. Nie zmieniaj. */
public interface PaymentGateway {
    /** Autoryzuje kwotę i zwraca identyfikator autoryzacji. */
    String authorize(String orderId, BigDecimal amount);

    void capture(String authorizationId);

    String status(String authorizationId);
}
