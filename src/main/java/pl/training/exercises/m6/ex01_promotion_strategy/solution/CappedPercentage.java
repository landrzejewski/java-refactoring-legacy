package pl.training.exercises.m6.ex01_promotion_strategy.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m6.ex01_promotion_strategy.Order;

/** Procent wartości koszyka, nie więcej niż limit (Black Friday). Niezmienny, więc współdzielony. */
record CappedPercentage(BigDecimal rate, BigDecimal cap) implements CampaignPolicy {
    @Override
    public BigDecimal discount(Order order) {
        // najpierw zaokrąglenie, potem limit - jak w start
        return order.total().multiply(rate).setScale(2, RoundingMode.HALF_UP).min(cap);
    }
}
