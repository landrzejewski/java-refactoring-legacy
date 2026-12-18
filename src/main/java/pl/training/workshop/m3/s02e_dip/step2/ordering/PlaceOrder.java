package pl.training.workshop.m3.s02e_dip.step2.ordering;

import java.math.BigDecimal;

import pl.training.workshop.m3.s02e_dip.Orders;

/**
 * Krok 2 - odwrócenie zależności: reguły zależą od własnej abstrakcji {@link PaymentGateway}. Pakiet
 * {@code ordering} nie importuje niczego z {@code infrastructure}; w teście bramkę zastępuje lambda.
 */
public final class PlaceOrder implements Orders {
    private final PaymentGateway payments;
    private int sequence;

    public PlaceOrder(PaymentGateway payments) {
        this.payments = payments;
    }

    @Override
    public String place(String customerId, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive: " + amount);
        }
        String orderId = "Z" + ++sequence;
        PaymentResult result = payments.charge(customerId, amount);
        return result.approved()
                ? orderId + " PAID " + result.transactionId()
                : orderId + " REJECTED " + result.declineReason();
    }
}
