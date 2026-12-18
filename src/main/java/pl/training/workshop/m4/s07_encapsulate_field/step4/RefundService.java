package pl.training.workshop.m4.s07_encapsulate_field.step4;

import java.math.BigDecimal;

/** Krok 3: zwrot wydaje karcie polecenie {@code refund}. */
public class RefundService {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. Zwraca saldo po zwrocie. */
    public BigDecimal refundToGiftCard(GiftCard card, BigDecimal amount) {
        return card.refund(amount);
    }
}
