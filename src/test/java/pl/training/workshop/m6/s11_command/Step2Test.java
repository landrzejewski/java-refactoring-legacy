package pl.training.workshop.m6.s11_command;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s11 step2")
final class Step2Test extends BackOfficeContractTest {
    @Override
    protected BackOffice newBackOffice(Orders orders, Payments payments, Invoices invoices) {
        return new pl.training.workshop.m6.s11_command.step2.BackOfficeRequestHandler(orders, payments, invoices);
    }
}
