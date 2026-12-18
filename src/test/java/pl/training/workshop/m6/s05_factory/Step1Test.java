package pl.training.workshop.m6.s05_factory;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s05 step1")
final class Step1Test extends InvoicingContractTest {
    @Override
    protected Invoicing newInvoicing(InvoiceNumbers numbers, Clock clock) {
        return new pl.training.workshop.m6.s05_factory.step1.OrderService(numbers, clock);
    }
}
