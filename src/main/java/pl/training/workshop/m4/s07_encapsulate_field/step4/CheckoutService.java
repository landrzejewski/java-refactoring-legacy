package pl.training.workshop.m4.s07_encapsulate_field.step4;

import java.math.BigDecimal;
import java.util.Date;

/** Krok 3: płatność wydaje karcie polecenie {@code redeem}, zamiast liczyć saldo samodzielnie. */
public class CheckoutService {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. Zwraca saldo po płatności. */
    public BigDecimal payWithGiftCard(GiftCard card, BigDecimal amount, Date now) {
        if (card.getExpiresAt().before(now)) {
            throw new IllegalStateException("karta " + card.getCode() + " wygasła");
        }
        return card.redeem(amount);
    }
}
