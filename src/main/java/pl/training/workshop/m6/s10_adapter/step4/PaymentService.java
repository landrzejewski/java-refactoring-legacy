package pl.training.workshop.m6.s10_adapter.step4;

import java.math.BigDecimal;

import pl.training.workshop.m6.s10_adapter.BankXmlClient;
import pl.training.workshop.m6.s10_adapter.DeclineLog;
import pl.training.workshop.m6.s10_adapter.OrderPayments;
import pl.training.workshop.m6.s10_adapter.PayApi;
import pl.training.workshop.m6.s10_adapter.Provider;

/**
 * Krok 4: klient rozmawia wyłącznie z interfejsem celu {@link PaymentGateway}. Adapter wybiera
 * {@link PaymentGateways#forProvider} raz, przy tworzeniu usługi - dostawca i tak był stały przez całe
 * życie obiektu, więc moment wyboru nie zmienia zachowania.
 *
 * <p>Konstruktor z dostawcą i dwoma klientami zostaje dla dotychczasowych wywołań. W korzeniu kompozycji
 * można już podać sam {@link PaymentGateway}, a w teście logiki zamówienia - prostą fałszywkę celu.
 */
public class PaymentService implements OrderPayments {
    private final PaymentGateway gateway;
    private final DeclineLog declines;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PaymentService(Provider provider, BankXmlClient bankXml, PayApi payApi, DeclineLog declines) {
        this(PaymentGateways.forProvider(provider, bankXml, payApi), declines);
    }

    PaymentService(PaymentGateway gateway, DeclineLog declines) {
        this.gateway = gateway;
        this.declines = declines;
    }

    @Override
    public boolean charge(String orderId, BigDecimal amount) {
        PaymentResult result = gateway.charge(orderId, amount);
        if (!result.accepted()) {
            declines.declined(orderId, result.reason());
        }
        return result.accepted();
    }
}
