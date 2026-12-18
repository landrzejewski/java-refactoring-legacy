package pl.training.workshop.m4.s11_basic_sequence;

import java.math.BigDecimal;

/** Bramka płatności: {@code false} oznacza odmowę. Kontrakt sceny - nie zmieniaj. */
public interface PaymentGateway {
    boolean charge(String customerId, BigDecimal amount);
}
