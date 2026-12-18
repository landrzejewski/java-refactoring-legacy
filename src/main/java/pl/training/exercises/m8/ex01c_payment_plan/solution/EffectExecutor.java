package pl.training.exercises.m8.ex01c_payment_plan.solution;

import java.util.List;

import pl.training.exercises.m8.ex01c_payment_plan.Effect;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentGateway;
import pl.training.exercises.m8.ex01c_payment_plan.Receipts;
import pl.training.exercises.m8.ex01c_payment_plan.ReviewQueue;

/** Imperatywna powłoka: wykonuje skutki planu po kolei. */
final class EffectExecutor {
    private final PaymentGateway gateway;
    private final ReviewQueue reviewQueue;
    private final Receipts receipts;

    EffectExecutor(PaymentGateway gateway, ReviewQueue reviewQueue, Receipts receipts) {
        this.gateway = gateway;
        this.reviewQueue = reviewQueue;
        this.receipts = receipts;
    }

    void execute(List<Effect> effects) {
        for (Effect effect : effects) {
            switch (effect) {
                case Effect.Charge charge -> gateway.charge(charge.orderId(), charge.amount());
                case Effect.QueueReview review -> reviewQueue.add(review.orderId());
                case Effect.SendReceipt receipt -> receipts.send(receipt.customerId(), receipt.orderId());
            }
        }
    }
}
