package pl.training.workshop.m6.s11_command;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s11 step3")
final class Step3Test extends BackOfficeContractTest {
    @Override
    protected BackOffice newBackOffice(Orders orders, Payments payments, Invoices invoices) {
        return new pl.training.workshop.m6.s11_command.step3.BackOfficeRequestHandler(orders, payments, invoices);
    }
}
