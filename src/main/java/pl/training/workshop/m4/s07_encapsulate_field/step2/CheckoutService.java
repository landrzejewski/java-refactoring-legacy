package pl.training.workshop.m4.s07_encapsulate_field.step2;

import java.math.BigDecimal;
import java.util.Date;

/** Krok 1: płatność czyta i zapisuje kartę przez metody dostępu. Obliczenie jest wciąż tutaj. */
public class CheckoutService {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. Zwraca saldo po płatności. */
    public BigDecimal payWithGiftCard(GiftCard card, BigDecimal amount, Date now) {
        if (card.getExpiresAt().before(now)) {
            throw new IllegalStateException("karta " + card.getCode() + " wygasła");
        }
        card.setBalance(card.getBalance().subtract(amount));
        return card.getBalance();
    }
}
