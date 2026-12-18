package pl.training.workshop.m3.s01c_yagni.step2;

import java.math.BigDecimal;

import pl.training.workshop.m3.s01c_yagni.CardGateway;

/** Płatność kartą. Zależność przez konstruktor - kompilator sprawdza typ, nie ma rzutowania z mapy. */
final class CardPayment implements PaymentPlugin {
    private final CardGateway gateway;

    CardPayment(CardGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public String pay(String orderId, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive: " + amount);
        }
        return "PAID " + orderId + " " + gateway.charge(orderId, amount);
    }
}
