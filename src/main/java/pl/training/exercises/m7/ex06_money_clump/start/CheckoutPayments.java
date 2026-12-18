package pl.training.exercises.m7.ex06_money_clump.start;

import java.math.BigDecimal;

/**
 * Klient bramki: płatność przy kasie (autoryzacja, potem obciążenie). Kwota i waluta przychodzą z formularza.
 * Punkt wejścia: konstruktor i {@code pay(orderId, amount, currency)} - nie zmieniaj sygnatur.
 */
public class CheckoutPayments {
    private final PaymentGateway gateway;

    public CheckoutPayments(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public String pay(String orderId, BigDecimal amount, String currency) {
        gateway.authorize(orderId, amount, currency);
        return gateway.charge(orderId, amount, currency);
    }
}
