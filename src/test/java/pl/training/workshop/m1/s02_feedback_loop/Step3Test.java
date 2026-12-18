package pl.training.workshop.m1.s02_feedback_loop;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s02 step3")
final class Step3Test extends FeedbackLoopContractTest {
    @Override
    protected OrderProcessing processor() {
        return new pl.training.workshop.m1.s02_feedback_loop.step3.OrderProcessor();
    }

    @Override
    protected QuantityPricing pricing() {
        return pl.training.workshop.m1.s02_feedback_loop.step3.BulkDiscount::lineTotal;
    }
}
