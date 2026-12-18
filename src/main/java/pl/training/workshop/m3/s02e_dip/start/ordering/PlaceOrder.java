package pl.training.workshop.m3.s02e_dip.start.ordering;

import java.math.BigDecimal;

import pl.training.workshop.m3.s02e_dip.HttpTransport;
import pl.training.workshop.m3.s02e_dip.Orders;
import pl.training.workshop.m3.s02e_dip.start.infrastructure.ChargeResponse;
import pl.training.workshop.m3.s02e_dip.start.infrastructure.HttpPaymentGateway;

/**
 * Reguły przyjęcia zamówienia (moduł wysokiego poziomu). Same tworzą klienta HTTP operatora płatności:
 * zależą od szczegółu technicznego w kodzie źródłowym i w czasie działania. Wymiana operatora albo biblioteki
 * HTTP wymaga zmiany i ponownego przetestowania tej klasy.
 */
public final class PlaceOrder implements Orders {
    private final HttpPaymentGateway payments;
    private int sequence;

    public PlaceOrder(HttpTransport http) {
        this.payments = new HttpPaymentGateway(http);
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
