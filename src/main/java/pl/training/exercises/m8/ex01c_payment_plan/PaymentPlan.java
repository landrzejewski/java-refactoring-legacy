package pl.training.exercises.m8.ex01c_payment_plan;

import java.util.List;

/** Plan płatności ze slajdu 8.1: odpowiedź i skutki do wykonania. */
public record PaymentPlan(PaymentResponse response, List<Effect> effects) {
}
