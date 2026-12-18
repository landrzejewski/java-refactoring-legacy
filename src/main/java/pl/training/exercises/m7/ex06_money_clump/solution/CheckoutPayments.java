package pl.training.exercises.m7.ex06_money_clump.solution;

import java.math.BigDecimal;

/** Klient przełączony: {@link Money} powstaje raz, na granicy (dane z formularza), i idzie dalej jako całość. */
public class CheckoutPayments {
    private final PaymentGateway gateway;

    public CheckoutPayments(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public String pay(String orderId, BigDecimal amount, String currency) {
        Money money = new Money(amount, currency);
        gateway.authorize(orderId, money);
        return gateway.charge(orderId, money);
    }
}
