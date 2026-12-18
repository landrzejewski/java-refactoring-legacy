package pl.training.exercises.m4.ex11_returns_sequence;

import java.math.BigDecimal;

/** Zwrot pieniędzy przez bramkę płatności: {@code false} oznacza odmowę. Kontrakt - nie zmieniaj. */
public interface RefundGateway {
    boolean refund(String orderId, BigDecimal amount);
}
