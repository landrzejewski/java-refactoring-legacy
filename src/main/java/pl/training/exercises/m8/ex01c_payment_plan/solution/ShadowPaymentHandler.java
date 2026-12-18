package pl.training.exercises.m8.ex01c_payment_plan.solution;

import pl.training.exercises.m8.ex01c_payment_plan.MismatchReport;
import pl.training.exercises.m8.ex01c_payment_plan.Order;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentPlan;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentResponse;
import pl.training.exercises.m8.ex01c_payment_plan.Payments;

/** Weryfikacja w cieniu dokładnie jak na slajdzie „Plan skutków w weryfikacji w cieniu”. */
final class ShadowPaymentHandler implements Payments {
    private final PaymentPlanner legacyPlanner;
    private final PaymentPlanner newPlanner;
    private final EffectExecutor executor;
    private final MismatchReport report;

    ShadowPaymentHandler(PaymentPlanner legacyPlanner, PaymentPlanner newPlanner, EffectExecutor executor,
            MismatchReport report) {
        this.legacyPlanner = legacyPlanner;
        this.newPlanner = newPlanner;
        this.executor = executor;
        this.report = report;
    }

    @Override
    public PaymentResponse handle(Order order) {
        PaymentPlan plan = legacyPlanner.plan(order);        // ścieżka autorytatywna
        try {
            PaymentPlan shadow = newPlanner.plan(order);     // cień: samo obliczenie
            if (!plan.equals(shadow)) {
                report.mismatch(order, plan, shadow);
            }
        } catch (RuntimeException e) {
            report.failure(order, e);                        // błąd cienia nie dotyka klienta
        }
        executor.execute(plan.effects());                    // skutki wykonuje się jeden raz
        return plan.response();
    }
}
