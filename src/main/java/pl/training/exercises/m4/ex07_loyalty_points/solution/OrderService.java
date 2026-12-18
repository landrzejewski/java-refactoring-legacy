package pl.training.exercises.m4.ex07_loyalty_points.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Rozwiązanie: serwis liczy, ile punktów należy się za kwotę, a konto samo je dopisuje. */
public class OrderService {

    public int orderPaid(LoyaltyAccount account, BigDecimal total) {
        return account.earn(total.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue());
    }
}
