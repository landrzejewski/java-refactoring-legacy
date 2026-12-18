package pl.training.workshop.m1.s02_feedback_loop;

import org.junit.jupiter.api.DisplayName;

/** Wariant bez publicznego miejsca reguły rabatu - testy reguły są pominięte. */
@DisplayName("m1/s02 step1")
final class Step1Test extends FeedbackLoopContractTest {
    @Override
    protected OrderProcessing processor() {
        return new pl.training.workshop.m1.s02_feedback_loop.step1.OrderProcessor();
    }
}
