package pl.training.workshop.m6.s11_command;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s11 step1")
final class Step1Test extends BackOfficeContractTest {
    @Override
    protected BackOffice newBackOffice(Orders orders, Payments payments, Invoices invoices) {
        return new pl.training.workshop.m6.s11_command.step1.BackOfficeRequestHandler(orders, payments, invoices);
    }
}
