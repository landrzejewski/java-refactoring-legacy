package pl.training.exercises.m6.ex13_return_lines;

import java.math.BigDecimal;

/** Bramka płatności: przelew zwrotu na konto klienta. Każde wywołanie to osobny przelew i osobna prowizja banku. */
public interface RefundGateway {
    void refund(String orderId, BigDecimal amount);
}
