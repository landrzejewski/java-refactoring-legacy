package pl.training.exercises.m6.ex01_promotion_strategy;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex01 solution")
final class SolutionTest extends PromotionsContractTest {
    @Override
    protected Promotions newPromotions() {
        return new pl.training.exercises.m6.ex01_promotion_strategy.solution.PromotionService();
    }
}
