package pl.training.exercises.m7.ex12_payment_facade.solution.checkout;

import pl.training.exercises.m7.ex12_payment_facade.solution.payments.PaymentFacade;

/** Strona „Moje zamówienia”: stan płatności. Nie zmieniaj konstruktora ani sygnatury {@code paymentStatus}. */
public class OrderTracking {
    private final PaymentFacade payments;

    public OrderTracking(PaymentFacade payments) {
        this.payments = payments;
    }

    public String paymentStatus(String authorizationId) {
        return payments.status(authorizationId);
    }
}
