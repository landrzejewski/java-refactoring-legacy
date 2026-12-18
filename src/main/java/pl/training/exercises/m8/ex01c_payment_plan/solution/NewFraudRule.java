package pl.training.exercises.m8.ex01c_payment_plan.solution;

import java.math.BigDecimal;
import java.util.Set;

import pl.training.exercises.m8.ex01c_payment_plan.Order;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentResponse.Decision;

/**
 * Nowa reguła działu bezpieczeństwa: rozszerzona lista krajów i weryfikacja „od 5000 zł”. Gotowa, ale nigdzie
 * nieużywana. Zanim zastąpi starą, ma przejść weryfikację w cieniu.
 */
final class NewFraudRule {
    private static final Set<String> BLOCKED = Set.of("KP", "IR");
    private static final BigDecimal REVIEW_FROM = new BigDecimal("5000.00");

    Decision decide(Order order) {
        if (order.country() == null) {
            throw new IllegalArgumentException("country required");
        }
        if (BLOCKED.contains(order.country())) {
            return Decision.REJECTED;
        }
        return order.amount().compareTo(REVIEW_FROM) >= 0 ? Decision.REVIEW : Decision.ACCEPTED;
    }
}
