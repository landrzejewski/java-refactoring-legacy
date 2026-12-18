package pl.training.workshop.m1.s02_feedback_loop;

import org.junit.jupiter.api.DisplayName;

/** Wariant bez publicznego miejsca reguły rabatu - testy reguły są pominięte. */
@DisplayName("m1/s02 start")
final class StartTest extends FeedbackLoopContractTest {
    @Override
    protected OrderProcessing processor() {
        return new pl.training.workshop.m1.s02_feedback_loop.start.OrderProcessor();
    }
}
