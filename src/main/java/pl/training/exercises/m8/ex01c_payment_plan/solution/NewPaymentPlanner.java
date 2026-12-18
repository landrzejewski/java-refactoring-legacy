package pl.training.exercises.m8.ex01c_payment_plan.solution;

import java.util.List;

import pl.training.exercises.m8.ex01c_payment_plan.Effect;
import pl.training.exercises.m8.ex01c_payment_plan.Order;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentPlan;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentResponse;

/** Nowa reguła w kształcie planu. Skutki wynikają z decyzji tak samo jak w starym planerze. */
final class NewPaymentPlanner implements PaymentPlanner {
    private final NewFraudRule rule = new NewFraudRule();

    @Override
    public PaymentPlan plan(Order order) {
        PaymentResponse.Decision decision = rule.decide(order);
        List<Effect> effects = switch (decision) {
            case REJECTED -> List.of();
            case REVIEW -> List.of(new Effect.QueueReview(order.orderId()));
            case ACCEPTED -> List.of(
                    new Effect.Charge(order.orderId(), order.amount()),
                    new Effect.SendReceipt(order.customerId(), order.orderId()));
        };
        return new PaymentPlan(new PaymentResponse(order.orderId(), decision), effects);
    }
}
