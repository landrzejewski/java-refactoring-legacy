package pl.training.exercises.m8.ex01c_payment_plan;

import java.math.BigDecimal;

/** Zaplanowany skutek płatności. Rekordy to wartości, więc plany można porównać przez {@code equals}. */
public sealed interface Effect {

    record Charge(String orderId, BigDecimal amount) implements Effect {
    }

    record QueueReview(String orderId) implements Effect {
    }

    record SendReceipt(String customerId, String orderId) implements Effect {
    }
}
