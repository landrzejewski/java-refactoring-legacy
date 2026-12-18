package pl.training.workshop.m6.s10_adapter;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s10 step3")
final class Step3Test extends OrderPaymentsContractTest {
    @Override
    protected OrderPayments newPayments(Provider provider, BankXmlClient bankXml, PayApi payApi, DeclineLog declines) {
        return new pl.training.workshop.m6.s10_adapter.step3.PaymentService(provider, bankXml, payApi, declines);
    }
}
