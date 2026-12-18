package pl.training.exercises.m6.ex07_returns_state;

import java.math.BigDecimal;

/** Bramka zwrotów. Może zgłosić wyjątek, gdy jest niedostępna. Nie zmieniaj. */
public interface RefundGateway {
    void refund(String returnId, BigDecimal amount);
}
