package pl.training.workshop.m6.s05_factory;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s05 start")
final class StartTest extends InvoicingContractTest {
    @Override
    protected Invoicing newInvoicing(InvoiceNumbers numbers, Clock clock) {
        return new pl.training.workshop.m6.s05_factory.start.OrderService(numbers, clock);
    }
}
