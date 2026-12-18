package pl.training.exercises.m4.ex07_loyalty_points.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Rozwiązanie: korekta po zwrocie to {@code revoke}, nie {@code spend} - zwrot nie może się nie udać. */
public class ReturnService {

    public int itemReturned(LoyaltyAccount account, BigDecimal refund) {
        return account.revoke(refund.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue());
    }
}
