package pl.training.exercises.m8.ex01c_payment_plan.start;

import pl.training.exercises.m8.ex01c_payment_plan.MismatchReport;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentGateway;
import pl.training.exercises.m8.ex01c_payment_plan.Payments;
import pl.training.exercises.m8.ex01c_payment_plan.Receipts;
import pl.training.exercises.m8.ex01c_payment_plan.ReviewQueue;

/** Składanie aplikacji. */
public final class PaymentApplication {
    private PaymentApplication() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. Raport nie jest jeszcze używany. */
    public static Payments create(PaymentGateway gateway, ReviewQueue reviewQueue, Receipts receipts,
            MismatchReport report) {
        return new PaymentService(gateway, reviewQueue, receipts);
    }
}
