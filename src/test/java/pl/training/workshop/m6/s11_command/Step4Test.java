package pl.training.workshop.m6.s11_command;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s11 step4")
final class Step4Test extends BackOfficeContractTest {
    @Override
    protected BackOffice newBackOffice(Orders orders, Payments payments, Invoices invoices) {
        return new pl.training.workshop.m6.s11_command.step4.BackOfficeRequestHandler(orders, payments, invoices);
    }
}
