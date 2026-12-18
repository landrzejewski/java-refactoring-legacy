package pl.training.workshop.m3.s05_away_from_pattern.step1;

import java.math.BigDecimal;

import pl.training.workshop.m3.s05_away_from_pattern.PaymentGateway;

/** Jedyna strategia płatności. */
final class CardPaymentStrategy implements PaymentStrategy {
    private final PaymentGateway gateway;

    CardPaymentStrategy(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public String pay(String orderId, BigDecimal amount) {
        try {
            return orderId + " PAID " + gateway.charge(orderId, amount);
        } catch (IllegalStateException declined) {
            return orderId + " DECLINED " + declined.getMessage();
        }
    }
}
