package pl.training.workshop.m3.s05_away_from_pattern.step3;

import java.math.BigDecimal;

import pl.training.workshop.m3.s05_away_from_pattern.Checkout;
import pl.training.workshop.m3.s05_away_from_pattern.PaymentGateway;

/** Krok 3: kasa i płatność kartą - dwie klasy zamiast pięciu. */
public final class ShopCheckout implements Checkout {
    private final CardPayment payment;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopCheckout(PaymentGateway gateway) {
        this.payment = new CardPayment(gateway);
    }

    @Override
    public String pay(String orderId, BigDecimal amount) {
        return payment.pay(orderId, amount);
    }
}
