package pl.training.workshop.m4.s07_encapsulate_field.start;

import java.math.BigDecimal;

/** Start: zwrot na kartę podarunkową. Klient sam liczy nowe saldo i zapisuje je w polu karty. */
public class RefundService {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. Zwraca saldo po zwrocie. */
    public BigDecimal refundToGiftCard(GiftCard card, BigDecimal amount) {
        card.balance = card.balance.add(amount);
        return card.balance;
    }
}
