package pl.training.exercises.m8.ex01c_payment_plan.solution;

import pl.training.exercises.m8.ex01c_payment_plan.MismatchReport;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentGateway;
import pl.training.exercises.m8.ex01c_payment_plan.Payments;
import pl.training.exercises.m8.ex01c_payment_plan.Receipts;
import pl.training.exercises.m8.ex01c_payment_plan.ReviewQueue;

/** Składanie aplikacji: tryb cienia. */
public final class PaymentApplication {
    private PaymentApplication() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static Payments create(PaymentGateway gateway, ReviewQueue reviewQueue, Receipts receipts,
            MismatchReport report) {
        return new ShadowPaymentHandler(new LegacyPaymentPlanner(), new NewPaymentPlanner(),
                new EffectExecutor(gateway, reviewQueue, receipts), report);
    }
}
