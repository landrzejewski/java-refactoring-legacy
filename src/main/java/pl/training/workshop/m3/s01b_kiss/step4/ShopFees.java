package pl.training.workshop.m3.s01b_kiss.step4;

import java.math.BigDecimal;

import pl.training.workshop.m3.s01b_kiss.PaymentFees;

/** Punkt wejścia sceny: każda opłata ma własnego właściciela. */
public final class ShopFees implements PaymentFees {
    private final CardFee cardFee = new CardFee();
    private final ReturnFee returnFee = new ReturnFee();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopFees() {
    }

    @Override
    public BigDecimal cardFee(BigDecimal amount) {
        return cardFee.of(amount);
    }

    @Override
    public BigDecimal returnFee(BigDecimal amount) {
        return returnFee.of(amount);
    }

    @Override
    public boolean isValidReturnNumber(String number) {
        return ReturnNumber.isValid(number);
    }
}
