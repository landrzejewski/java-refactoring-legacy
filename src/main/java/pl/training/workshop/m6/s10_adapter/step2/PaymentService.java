package pl.training.workshop.m6.s10_adapter.step2;

import java.math.BigDecimal;

import pl.training.workshop.m6.s10_adapter.BankXmlClient;
import pl.training.workshop.m6.s10_adapter.ChargeRequest;
import pl.training.workshop.m6.s10_adapter.DeclineLog;
import pl.training.workshop.m6.s10_adapter.OrderPayments;
import pl.training.workshop.m6.s10_adapter.PayApi;
import pl.training.workshop.m6.s10_adapter.PaymentDeclinedException;
import pl.training.workshop.m6.s10_adapter.Provider;

/**
 * Krok 2: gałąź banku przeniesiona do adaptera {@link BankXmlGateway}. Gałąź PayApi jest jeszcze metodą
 * tej klasy - warianty przenosimy po jednym.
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
        PaymentGateway gateway = provider == Provider.BANK_XML ? new BankXmlGateway(bankXml) : this::chargePayApi;
        PaymentResult result = gateway.charge(orderId, amount);
        if (!result.accepted()) {
            declines.declined(orderId, result.reason());
        }
        return result.accepted();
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
