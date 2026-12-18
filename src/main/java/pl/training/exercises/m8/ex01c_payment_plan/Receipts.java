package pl.training.exercises.m8.ex01c_payment_plan;

/** Wysyłka potwierdzeń płatności. */
public interface Receipts {
    void send(String customerId, String orderId);
}
