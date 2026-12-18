package pl.training.workshop.m4.s07_encapsulate_field.start;

import java.math.BigDecimal;
import java.util.Date;

/** Start: płatność kartą podarunkową. Klient sam liczy nowe saldo i zapisuje je w polu karty. */
public class CheckoutService {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. Zwraca saldo po płatności. */
    public BigDecimal payWithGiftCard(GiftCard card, BigDecimal amount, Date now) {
        if (card.expiresAt.before(now)) {
            throw new IllegalStateException("karta " + card.code + " wygasła");
        }
        card.balance = card.balance.subtract(amount);
        return card.balance;
    }
}
