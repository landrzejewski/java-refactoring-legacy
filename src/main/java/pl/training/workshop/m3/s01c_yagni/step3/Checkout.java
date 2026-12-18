package pl.training.workshop.m3.s01c_yagni.step3;

import java.math.BigDecimal;

import pl.training.workshop.m3.s01c_yagni.CardGateway;
import pl.training.workshop.m3.s01c_yagni.Payments;

/**
 * Krok 1: kasa woła jedyną metodę płatności wprost. Sprawdzenie nazwy metody, które robił rejestr, przechodzi
 * tutaj - komunikat błędu jest częścią zachowania. Rejestr usunięty w kroku 2, interfejs wtyczki w kroku 3.
 */
public final class Checkout implements Payments {
    private static final String CARD = "card";

    private final CardPayment card;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Checkout(CardGateway gateway) {
        this.card = new CardPayment(gateway);
    }

    @Override
    public String pay(String orderId, BigDecimal amount, String method) {
        if (!CARD.equals(method)) {
            throw new IllegalArgumentException("unsupported payment method: " + method);
        }
        return card.pay(orderId, amount);
    }
}
