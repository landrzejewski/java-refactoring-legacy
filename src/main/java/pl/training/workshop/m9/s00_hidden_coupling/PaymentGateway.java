package pl.training.workshop.m9.s00_hidden_coupling;

import java.math.BigDecimal;

/** Bramka płatności (system zewnętrzny). Obciążenie, które się udało, jest faktem - nie cofa go wyjątek w sklepie. */
public interface PaymentGateway {
    void charge(String orderId, BigDecimal amount);
}
