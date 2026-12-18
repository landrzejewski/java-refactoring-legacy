package pl.training.exercises.m8.ex01c_payment_plan;

/** Kolejka ręcznej weryfikacji płatności przez dział bezpieczeństwa. */
public interface ReviewQueue {
    void add(String orderId);
}
