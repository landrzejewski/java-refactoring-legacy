package pl.training.exercises.m8.ex01c_payment_plan;

/**
 * Kontrakt ćwiczenia. Nie zmieniaj. Punkt wejścia:
 * {@code PaymentApplication.create(PaymentGateway, ReviewQueue, Receipts, MismatchReport)}.
 */
public interface Payments {
    PaymentResponse handle(Order order);
}
