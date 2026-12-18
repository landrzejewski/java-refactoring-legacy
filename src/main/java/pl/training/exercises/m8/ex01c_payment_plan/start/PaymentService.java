package pl.training.exercises.m8.ex01c_payment_plan.start;

import java.math.BigDecimal;

import pl.training.exercises.m8.ex01c_payment_plan.Order;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentGateway;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentResponse;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentResponse.Decision;
import pl.training.exercises.m8.ex01c_payment_plan.Payments;
import pl.training.exercises.m8.ex01c_payment_plan.Receipts;
import pl.training.exercises.m8.ex01c_payment_plan.ReviewQueue;

/**
 * Start: decyzja o płatności przeplata się z obciążeniem karty, kolejką weryfikacji i potwierdzeniem.
 * Uruchomienie drugiej implementacji „obok” obciążyłoby kartę klienta dwa razy.
 */
public class PaymentService implements Payments {
    private static final BigDecimal REVIEW_ABOVE = new BigDecimal("5000.00");

    private final PaymentGateway gateway;
    private final ReviewQueue reviewQueue;
    private final Receipts receipts;

    public PaymentService(PaymentGateway gateway, ReviewQueue reviewQueue, Receipts receipts) {
        this.gateway = gateway;
        this.reviewQueue = reviewQueue;
        this.receipts = receipts;
    }

    @Override
    public PaymentResponse handle(Order order) {
        if ("KP".equals(order.country())) {
            return new PaymentResponse(order.orderId(), Decision.REJECTED);
        }
        if (order.amount().compareTo(REVIEW_ABOVE) > 0) {
            reviewQueue.add(order.orderId());
            return new PaymentResponse(order.orderId(), Decision.REVIEW);
        }
        gateway.charge(order.orderId(), order.amount());
        receipts.send(order.customerId(), order.orderId());
        return new PaymentResponse(order.orderId(), Decision.ACCEPTED);
    }
}
