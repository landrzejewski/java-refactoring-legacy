package pl.training.workshop.m6.s10_adapter;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s10 step1")
final class Step1Test extends OrderPaymentsContractTest {
    @Override
    protected OrderPayments newPayments(Provider provider, BankXmlClient bankXml, PayApi payApi, DeclineLog declines) {
        return new pl.training.workshop.m6.s10_adapter.step1.PaymentService(provider, bankXml, payApi, declines);
    }
}
