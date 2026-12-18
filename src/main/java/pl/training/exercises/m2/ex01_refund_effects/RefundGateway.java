package pl.training.exercises.m2.ex01_refund_effects;

import java.math.BigDecimal;

/** Bramka płatności: zwrot pieniędzy na kartę. Może zgłosić wyjątek, gdy jest niedostępna. Nie zmieniaj. */
public interface RefundGateway {
    void refund(String orderId, BigDecimal amount);
}
