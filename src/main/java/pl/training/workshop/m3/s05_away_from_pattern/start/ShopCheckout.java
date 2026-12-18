package pl.training.workshop.m3.s05_away_from_pattern.start;

import java.math.BigDecimal;

import pl.training.workshop.m3.s05_away_from_pattern.Checkout;
import pl.training.workshop.m3.s05_away_from_pattern.PaymentGateway;

/** Kasa. Płaci przez fabrykę, interfejs strategii z jedną implementacją i dekorator, który nic nie robi. */
public final class ShopCheckout implements Checkout {
    private final PaymentStrategy payment;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopCheckout(PaymentGateway gateway) {
        this.payment = new LoggingPaymentDecorator(PaymentStrategyFactory.create(gateway));
    }

    @Override
    public String pay(String orderId, BigDecimal amount) {
        return payment.pay(orderId, amount);
    }
}
