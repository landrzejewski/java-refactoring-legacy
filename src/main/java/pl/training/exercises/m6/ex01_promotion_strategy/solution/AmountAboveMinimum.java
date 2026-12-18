package pl.training.exercises.m6.ex01_promotion_strategy.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex01_promotion_strategy.Order;

/** Stała kwota od minimalnej wartości koszyka (newsletter). Minimum włącznie. */
record AmountAboveMinimum(BigDecimal minimum, BigDecimal amount) implements CampaignPolicy {
    @Override
    public BigDecimal discount(Order order) {
        return order.total().compareTo(minimum) >= 0 ? amount : BigDecimal.ZERO;
    }
}
