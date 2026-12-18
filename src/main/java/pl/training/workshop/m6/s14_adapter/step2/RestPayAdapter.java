package pl.training.workshop.m6.s14_adapter.step2;

import pl.training.workshop.m6.s14_adapter.PaymentResult;
import pl.training.workshop.m6.s14_adapter.RestPayClient;
import pl.training.workshop.m6.s14_adapter.RestPayClient.ChargeRequest;
import pl.training.workshop.m6.s14_adapter.RestPayClient.RestPayException;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: adapter nowej bramki - implementuje cel {@link PaymentGateway} i tłumaczy wywołanie
 * na język {@code RestPayClient} (adaptowanego).
 *
 * <p>Co tłumaczy: {@code Money} na {@code ChargeRequest} w złotych z walutą "PLN" oraz sposób
 * zgłaszania odmowy - wyjątek {@code RestPayException} staje się wynikiem
 * {@code declined(code)}. Łapie tylko wyjątek odmowy; inne błędy (np. awaria sieci)
 * przechodzą dalej, bo nie są odmową płatności.
 */
public final class RestPayAdapter implements PaymentGateway {
    private final RestPayClient rest;

    public RestPayAdapter(RestPayClient rest) {
        this.rest = rest;
    }

    @Override
    public PaymentResult pay(String reservationId, Money amount) {
        try {
            return PaymentResult.accepted(
                    rest.charge(new ChargeRequest(amount.amount(), "PLN", reservationId))
                            .transactionId());
        } catch (RestPayException exception) {
            return PaymentResult.declined(exception.code());
        }
    }
}
