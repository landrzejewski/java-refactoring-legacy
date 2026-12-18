package pl.training.workshop.m6.s10_adapter.step4;

import java.math.BigDecimal;

import pl.training.workshop.m6.s10_adapter.ChargeRequest;
import pl.training.workshop.m6.s10_adapter.PayApi;
import pl.training.workshop.m6.s10_adapter.PaymentDeclinedException;

/**
 * Adapter obiektowy na SDK PayApi (kod ze slajdu „Ujednolicenie interfejsów Adapterem”).
 *
 * <p>Odmowa zgłaszana wyjątkiem staje się zwykłym wynikiem. Łapiemy TYLKO {@link PaymentDeclinedException}:
 * awaria techniczna (np. przekroczony czas) nie jest odmową i musi dalej lecieć jako wyjątek.
 * Kwota idzie do dostawcy bez zmian - także z trzema miejscami po przecinku, jak w starym kodzie.
 */
record PayApiGateway(PayApi payApi) implements PaymentGateway {
    @Override
    public PaymentResult charge(String orderId, BigDecimal amount) {
        try {
            payApi.charge(new ChargeRequest(amount, "PLN", orderId));
            return PaymentResult.approved();
        } catch (PaymentDeclinedException e) {
            return PaymentResult.declined(e.reasonCode()); // odmowa jako zwykły wynik
        }
    }
}
