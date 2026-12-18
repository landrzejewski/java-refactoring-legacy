package pl.training.workshop.m4.s03_inline;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s03_inline.step1.CartService;
import pl.training.workshop.m4.s03_inline.step1.CourierRating;
import pl.training.workshop.m4.s03_inline.step1.ExpressCourierRating;
import pl.training.workshop.m4.s03_inline.step1.OrderQueries;

@DisplayName("m4/s03 step1")
final class Step1Test extends InlineContractTest {
    @Override
    protected CartOperations newCartService() {
        return new CartService();
    }

    @Override
    protected SettlementQuery newOrderQueries() {
        return new OrderQueries();
    }

    @Override
    protected RatingPolicy newStandardRating() {
        return new CourierRating();
    }

    @Override
    protected RatingPolicy newExpressRating() {
        return new ExpressCourierRating();
    }
}
