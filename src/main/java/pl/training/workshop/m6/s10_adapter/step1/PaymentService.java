package pl.training.workshop.m6.s10_adapter.step1;

import java.math.BigDecimal;

import pl.training.workshop.m6.s10_adapter.BankXmlClient;
import pl.training.workshop.m6.s10_adapter.ChargeRequest;
import pl.training.workshop.m6.s10_adapter.DeclineLog;
import pl.training.workshop.m6.s10_adapter.OrderPayments;
import pl.training.workshop.m6.s10_adapter.PayApi;
import pl.training.workshop.m6.s10_adapter.PaymentDeclinedException;
import pl.training.workshop.m6.s10_adapter.Provider;

/**
 * Krok 1: interfejs celu {@link PaymentGateway} i wynik {@link PaymentResult} zdefiniowane z punktu widzenia
 * klienta. Pierwsze „implementacje” to referencje do dotychczasowego kodu gałęzi, wyodrębnionego do metod.
 *
 * <p>Zapis odmowy w dzienniku to sprawa sklepu, nie dostawcy - wyszedł z gałęzi i jest teraz w jednym miejscu.
 */
public class PaymentService implements OrderPayments {
    private final Provider provider;
    private final BankXmlClient bankXml;
    private final PayApi payApi;
    private final DeclineLog declines;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PaymentService(Provider provider, BankXmlClient bankXml, PayApi payApi, DeclineLog declines) {
        this.provider = provider;
        this.bankXml = bankXml;
        this.payApi = payApi;
        this.declines = declines;
    }

    @Override
    public boolean charge(String orderId, BigDecimal amount) {
        PaymentGateway gateway = provider == Provider.BANK_XML ? this::chargeBankXml : this::chargePayApi;
        PaymentResult result = gateway.charge(orderId, amount);
        if (!result.accepted()) {
            declines.declined(orderId, result.reason());
        }
        return result.accepted();
    }

    private PaymentResult chargeBankXml(String orderId, BigDecimal amount) {
        long grosze = amount.movePointRight(2).longValueExact();
        String response = bankXml.post("<charge><order>" + orderId + "</order><amount>" + grosze
                + "</amount><currency>PLN</currency></charge>");
        if (response.contains("<status>OK</status>")) {
            return PaymentResult.approved();
        }
        int start = response.indexOf("<reason>");
        int end = response.indexOf("</reason>");
        String reason = start >= 0 && end > start ? response.substring(start + "<reason>".length(), end) : "unknown";
        return PaymentResult.declined(reason);
    }

    private PaymentResult chargePayApi(String orderId, BigDecimal amount) {
        try {
            payApi.charge(new ChargeRequest(amount, "PLN", orderId));
            return PaymentResult.approved();
        } catch (PaymentDeclinedException e) {
            return PaymentResult.declined(e.reasonCode());
        }
    }
}
