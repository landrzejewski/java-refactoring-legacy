package pl.training.workshop.m3.s02e_dip.step1.ordering;

import java.math.BigDecimal;

import pl.training.workshop.m3.s02e_dip.Orders;
import pl.training.workshop.m3.s02e_dip.step1.infrastructure.ChargeResponse;
import pl.training.workshop.m3.s02e_dip.step1.infrastructure.HttpPaymentGateway;

/**
 * Krok 1 - samo wstrzykiwanie zależności (DI): obiekt bramki przychodzi przez konstruktor. Miejsce tworzenia
 * się zmieniło, ale typ parametru to nadal {@code HttpPaymentGateway}: reguły wciąż importują szczegół
 * techniczny. DI to nie DIP (slajd 3.2 „DIP a wstrzykiwanie zależności”).
 */
public final class PlaceOrder implements Orders {
    private final HttpPaymentGateway payments;
    private int sequence;

    public PlaceOrder(HttpPaymentGateway payments) {
        this.payments = payments;
    }

    @Override
    public String place(String customerId, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive: " + amount);
        }
        String orderId = "Z" + ++sequence;
        ChargeResponse response = payments.charge(customerId, amount);
        return response.approved()
                ? orderId + " PAID " + response.transactionId()
                : orderId + " REJECTED " + response.declineReason();
    }
}
