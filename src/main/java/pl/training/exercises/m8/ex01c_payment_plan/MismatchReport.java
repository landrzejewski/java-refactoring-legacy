package pl.training.exercises.m8.ex01c_payment_plan;

/** Raport weryfikacji w cieniu, jak na slajdzie: rozbieżności i błędy nowej implementacji. */
public interface MismatchReport {
    void mismatch(Order order, PaymentPlan legacy, PaymentPlan shadow);

    void failure(Order order, RuntimeException error);
}
