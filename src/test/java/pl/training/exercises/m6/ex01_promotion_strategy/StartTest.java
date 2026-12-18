package pl.training.exercises.m6.ex01_promotion_strategy;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex01 start")
final class StartTest extends PromotionsContractTest {
    @Override
    protected Promotions newPromotions() {
        return new pl.training.exercises.m6.ex01_promotion_strategy.start.PromotionService();
    }
}
