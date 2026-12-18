package pl.training.workshop.m3.s05_away_from_pattern.step1;

import java.math.BigDecimal;

import pl.training.workshop.m3.s05_away_from_pattern.Checkout;
import pl.training.workshop.m3.s05_away_from_pattern.PaymentGateway;

/** Krok 1: kasa woła konstruktor zamiast fabryki; fabryka bez klientów usunięta. */
public final class ShopCheckout implements Checkout {
    private final PaymentStrategy payment;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopCheckout(PaymentGateway gateway) {
        this.payment = new LoggingPaymentDecorator(new CardPaymentStrategy(gateway));
    }

    @Override
    public String pay(String orderId, BigDecimal amount) {
        return payment.pay(orderId, amount);
    }
}
