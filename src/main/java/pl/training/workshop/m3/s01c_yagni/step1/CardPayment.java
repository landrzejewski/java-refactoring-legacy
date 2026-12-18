package pl.training.workshop.m3.s01c_yagni.step1;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m3.s01c_yagni.CardGateway;

/** Jedyna wtyczka. Zależność dostaje przez {@code init} i rzutowanie z mapy - kompilator nic nie sprawdzi. */
final class CardPayment implements PaymentPlugin {
    private CardGateway gateway;

    public CardPayment() {
    }

    CardPayment(CardGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public String name() {
        return "card";
    }

    @Override
    public void init(Map<String, Object> context) {
        this.gateway = (CardGateway) context.get("cardGateway");
    }

    @Override
    public String pay(String orderId, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive: " + amount);
        }
        return "PAID " + orderId + " " + gateway.charge(orderId, amount);
    }
}
