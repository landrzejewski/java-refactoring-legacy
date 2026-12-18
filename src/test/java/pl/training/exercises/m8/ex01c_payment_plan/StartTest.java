package pl.training.exercises.m8.ex01c_payment_plan;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/ex01c start")
final class StartTest extends PaymentPlanContractTest {
    @Override
    protected Payments payments(PaymentGateway gateway, ReviewQueue reviewQueue, Receipts receipts,
            MismatchReport report) {
        return pl.training.exercises.m8.ex01c_payment_plan.start.PaymentApplication.create(gateway, reviewQueue, receipts, report);
    }
}
