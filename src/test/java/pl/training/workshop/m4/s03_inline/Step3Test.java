package pl.training.workshop.m4.s03_inline;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s03_inline.step3.CartService;
import pl.training.workshop.m4.s03_inline.step3.CourierRating;
import pl.training.workshop.m4.s03_inline.step3.ExpressCourierRating;
import pl.training.workshop.m4.s03_inline.step3.OrderQueries;

@DisplayName("m4/s03 step3")
final class Step3Test extends InlineContractTest {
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
