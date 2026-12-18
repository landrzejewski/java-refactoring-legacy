package pl.training.exercises.m3.ex03_loyalty_account.start;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex03_loyalty_account.NotEnoughPoints;

/** Kasa: sama sprawdza saldo i sama je zmienia. */
class CheckoutRedemption {
    private static final BigDecimal POINT_VALUE = new BigDecimal("0.10");

    BigDecimal redeem(LoyaltyAccount account, int points) {
        if (account.getPoints() < points) {
            throw new NotEnoughPoints(account.getPoints(), points);
        }
        account.setPoints(account.getPoints() - points);
        return POINT_VALUE.multiply(BigDecimal.valueOf(points));
    }
}
