package pl.training.exercises.m3.ex03_loyalty_account.solution;

import java.math.BigDecimal;

/** Kasa: zleca wymianę kontu i liczy wartość rabatu. */
class CheckoutRedemption {
    private static final BigDecimal POINT_VALUE = new BigDecimal("0.10");

    BigDecimal redeem(LoyaltyAccount account, int points) {
        account.redeem(points);
        return POINT_VALUE.multiply(BigDecimal.valueOf(points));
    }
}
