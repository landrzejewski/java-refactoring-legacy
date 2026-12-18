package pl.training.exercises.m2.ex03_invoice_due_date;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex03 start")
final class StartTest extends InvoiceContractTest {
    @Override
    protected Invoicing newIssuer(Clock clock) {
        return new pl.training.exercises.m2.ex03_invoice_due_date.start.InvoiceIssuer(clock);
    }
}
