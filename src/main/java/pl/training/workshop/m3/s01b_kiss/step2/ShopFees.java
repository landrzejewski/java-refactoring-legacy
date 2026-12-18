package pl.training.workshop.m3.s01b_kiss.step2;

import java.math.BigDecimal;

import pl.training.workshop.m3.s01b_kiss.PaymentFees;

/** Punkt wejścia sceny: kasa i dział zwrotów korzystają z tych samych pomocników. */
public final class ShopFees implements PaymentFees {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopFees() {
    }

    @Override
    public BigDecimal cardFee(BigDecimal amount) {
        return Fees.cardFee(amount);
    }

    @Override
    public BigDecimal returnFee(BigDecimal amount) {
        return Fees.returnFee(amount);
    }

    @Override
    public boolean isValidReturnNumber(String number) {
        return ReturnNumbers.valid(number);
    }
}
