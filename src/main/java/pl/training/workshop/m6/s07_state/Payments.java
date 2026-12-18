package pl.training.workshop.m6.s07_state;

import java.math.BigDecimal;

/** Bramka płatności. Obciążenie może zgłosić wyjątek, gdy bramka jest niedostępna albo odrzuci kartę. */
public interface Payments {
    void charge(String orderId, BigDecimal amount);

    void refund(String orderId);
}
