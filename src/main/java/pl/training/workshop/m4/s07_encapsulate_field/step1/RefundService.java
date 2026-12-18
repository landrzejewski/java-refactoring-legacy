package pl.training.workshop.m4.s07_encapsulate_field.step1;

import java.math.BigDecimal;

/** Krok 1: zwrot czyta i zapisuje kartę przez metody dostępu. Obliczenie jest wciąż tutaj. */
public class RefundService {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. Zwraca saldo po zwrocie. */
    public BigDecimal refundToGiftCard(GiftCard card, BigDecimal amount) {
        card.setBalance(card.getBalance().add(amount));
        return card.getBalance();
    }
}
