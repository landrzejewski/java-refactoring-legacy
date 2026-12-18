package pl.training.workshop.m4.s09_encapsulate_conditional;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s09_encapsulate_conditional.step3.Order;
import pl.training.workshop.m4.s09_encapsulate_conditional.step3.OrderCancellationController;
import pl.training.workshop.m4.s09_encapsulate_conditional.step3.RefundPolicy;

@DisplayName("m4/s09 step3")
final class Step3Test extends CancellationContractTest<Order> {
    @Override
    protected Order newOrder(String id, Status status, LocalDateTime paidAt, LocalDateTime shippedAt) {
        return new Order(id, status, paidAt, shippedAt);
    }

    @Override
    protected boolean canCancel(Order order, LocalDateTime now, Payments payments) {
        return new OrderCancellationController(payments).canCancel(order, now);
    }

    @Override
    protected String cancel(Order order, LocalDateTime now, Payments payments) {
        return new OrderCancellationController(payments).cancel(order, now);
    }

    @Override
    protected boolean canRefund(Order order, LocalDateTime now) {
        return new RefundPolicy().canRefund(order, now);
    }

    @Override
    protected Status statusOf(Order order) {
        return order.status();
    }
}
