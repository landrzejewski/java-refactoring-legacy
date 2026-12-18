package pl.training.exercises.m8.ex01c_payment_plan;

import java.math.BigDecimal;

/** Bramka płatności - każde wywołanie obciąża kartę klienta. */
public interface PaymentGateway {
    void charge(String orderId, BigDecimal amount);
}
