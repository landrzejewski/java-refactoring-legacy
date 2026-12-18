package pl.training.workshop.m3.s02e_dip.step1.infrastructure;

import java.math.BigDecimal;

import pl.training.workshop.m3.s02e_dip.HttpTransport;

/** Klient HTTP operatora płatności: format formularza i odpowiedzi to szczegół techniczny. */
public final class HttpPaymentGateway {
    private static final String URL = "https://pay.example.com/charge";

    private final HttpTransport http;

    public HttpPaymentGateway(HttpTransport http) {
        this.http = http;
    }

    public ChargeResponse charge(String customerId, BigDecimal amount) {
        String response = http.post(URL, "customer=" + customerId + "&amount=" + amount);
        String[] parts = response.split(" ", 2);
        return parts[0].equals("APPROVED")
                ? new ChargeResponse(true, parts[1], null)
                : new ChargeResponse(false, null, parts[1]);
    }
}
