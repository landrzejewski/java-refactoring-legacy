package pl.training.exercises.m6.ex01_promotion_strategy.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex01_promotion_strategy.Order;
import pl.training.exercises.m6.ex01_promotion_strategy.Promotions;

/**
 * Rozwiązanie: kontekst Strategii. Kod kampanii przychodzi z każdym koszykiem, więc strategię wybieramy
 * przy liczeniu rabatu, a nie w konstruktorze.
 */
public class PromotionService implements Promotions {

    public PromotionService() {
    }

    @Override
    public BigDecimal discount(Order order, String campaignCode) {
        return Campaigns.forCode(campaignCode).discount(order);
    }

    @Override
    public BigDecimal amountDue(Order order, String campaignCode) {
        return order.total().subtract(discount(order, campaignCode));
    }
}
