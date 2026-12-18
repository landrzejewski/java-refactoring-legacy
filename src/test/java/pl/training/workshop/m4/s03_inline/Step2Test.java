package pl.training.workshop.m4.s03_inline;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s03_inline.step2.CartService;
import pl.training.workshop.m4.s03_inline.step2.CourierRating;
import pl.training.workshop.m4.s03_inline.step2.ExpressCourierRating;
import pl.training.workshop.m4.s03_inline.step2.OrderQueries;

@DisplayName("m4/s03 step2")
final class Step2Test extends InlineContractTest {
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
