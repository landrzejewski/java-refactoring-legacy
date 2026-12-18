package pl.training.workshop.m3.s02e_dip.step2.infrastructure;

import java.math.BigDecimal;

import pl.training.workshop.m3.s02e_dip.HttpTransport;
import pl.training.workshop.m3.s02e_dip.step2.ordering.PaymentGateway;
import pl.training.workshop.m3.s02e_dip.step2.ordering.PaymentResult;

/** Szczegół techniczny implementuje abstrakcję reguł. Format HTTP zostaje tutaj. */
public final class HttpPaymentGateway implements PaymentGateway {
    private static final String URL = "https://pay.example.com/charge";

    private final HttpTransport http;

    public HttpPaymentGateway(HttpTransport http) {
        this.http = http;
    }

    @Override
    public PaymentResult charge(String customerId, BigDecimal amount) {
        String response = http.post(URL, "customer=" + customerId + "&amount=" + amount);
        String[] parts = response.split(" ", 2);
        return parts[0].equals("APPROVED")
                ? new PaymentResult(true, parts[1], null)
                : new PaymentResult(false, null, parts[1]);
    }
}
