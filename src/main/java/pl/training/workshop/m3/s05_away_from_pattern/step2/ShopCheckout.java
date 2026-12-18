package pl.training.workshop.m3.s05_away_from_pattern.step2;

import java.math.BigDecimal;

import pl.training.workshop.m3.s05_away_from_pattern.Checkout;
import pl.training.workshop.m3.s05_away_from_pattern.PaymentGateway;

/** Krok 2: przelotowy dekorator usunięty - kasa woła strategię wprost. */
public final class ShopCheckout implements Checkout {
    private final PaymentStrategy payment;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopCheckout(PaymentGateway gateway) {
        this.payment = new CardPaymentStrategy(gateway);
    }

    @Override
    public String pay(String orderId, BigDecimal amount) {
        return payment.pay(orderId, amount);
    }
}
