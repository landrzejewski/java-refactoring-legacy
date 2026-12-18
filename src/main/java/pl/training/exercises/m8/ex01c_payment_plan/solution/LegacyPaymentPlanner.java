package pl.training.exercises.m8.ex01c_payment_plan.solution;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m8.ex01c_payment_plan.Effect;
import pl.training.exercises.m8.ex01c_payment_plan.Order;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentPlan;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentResponse;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentResponse.Decision;

/** Stara reguła wydzielona z {@code PaymentService.handle}: te same warunki, skutki jako plan. */
final class LegacyPaymentPlanner implements PaymentPlanner {
    private static final BigDecimal REVIEW_ABOVE = new BigDecimal("5000.00");

    @Override
    public PaymentPlan plan(Order order) {
        if ("KP".equals(order.country())) {
            return new PaymentPlan(new PaymentResponse(order.orderId(), Decision.REJECTED), List.of());
        }
        if (order.amount().compareTo(REVIEW_ABOVE) > 0) {
            return new PaymentPlan(new PaymentResponse(order.orderId(), Decision.REVIEW),
                    List.of(new Effect.QueueReview(order.orderId())));
        }
        return new PaymentPlan(new PaymentResponse(order.orderId(), Decision.ACCEPTED), List.of(
                new Effect.Charge(order.orderId(), order.amount()),
                new Effect.SendReceipt(order.customerId(), order.orderId())));
    }
}
