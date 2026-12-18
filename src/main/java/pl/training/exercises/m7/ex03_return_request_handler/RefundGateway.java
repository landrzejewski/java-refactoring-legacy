package pl.training.exercises.m7.ex03_return_request_handler;

import java.math.BigDecimal;

/** Bramka zwrotów płatności. Może zgłosić wyjątek, gdy jest niedostępna. Nie zmieniaj. */
public interface RefundGateway {
    void refund(String orderId, BigDecimal amount);
}
