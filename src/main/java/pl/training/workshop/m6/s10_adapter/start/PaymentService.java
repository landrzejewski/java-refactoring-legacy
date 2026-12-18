package pl.training.workshop.m6.s10_adapter.start;

import java.math.BigDecimal;

import pl.training.workshop.m6.s10_adapter.BankXmlClient;
import pl.training.workshop.m6.s10_adapter.ChargeRequest;
import pl.training.workshop.m6.s10_adapter.DeclineLog;
import pl.training.workshop.m6.s10_adapter.OrderPayments;
import pl.training.workshop.m6.s10_adapter.PayApi;
import pl.training.workshop.m6.s10_adapter.PaymentDeclinedException;
import pl.training.workshop.m6.s10_adapter.Provider;

/**
 * Start: kod płatności zna szczegóły obu dostawców (slajd 6.10, klasy alternatywne o różnych interfejsach).
 *
 * <p>Jedna gałąź liczy grosze i szuka statusu w odpowiedzi XML, druga podaje złote i łapie wyjątek.
 * Trzeci dostawca to trzecia gałąź w tej metodzie, a test logiki zamówienia musi znać oba protokoły.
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
        if (provider == Provider.BANK_XML) {
            long grosze = amount.movePointRight(2).longValueExact();
            String response = bankXml.post("<charge><order>" + orderId + "</order><amount>" + grosze
                    + "</amount><currency>PLN</currency></charge>");
            if (response.contains("<status>OK</status>")) {
                return true;
            }
            int start = response.indexOf("<reason>");
            int end = response.indexOf("</reason>");
            String reason = start >= 0 && end > start ? response.substring(start + "<reason>".length(), end) : "unknown";
            declines.declined(orderId, reason);
            return false;
        } else {
            try {
                payApi.charge(new ChargeRequest(amount, "PLN", orderId));
                return true;
            } catch (PaymentDeclinedException e) {
                declines.declined(orderId, e.reasonCode());
                return false;
            }
        }
    }
}
