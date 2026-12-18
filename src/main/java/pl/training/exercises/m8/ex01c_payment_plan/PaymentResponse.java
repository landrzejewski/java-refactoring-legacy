package pl.training.exercises.m8.ex01c_payment_plan;

/** Odpowiedź dla klienta: decyzja w sprawie płatności. */
public record PaymentResponse(String orderId, Decision decision) {

    public enum Decision { ACCEPTED, REVIEW, REJECTED }
}
