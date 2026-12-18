package pl.training.workshop.m6.s09_composite;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s09 step1")
final class Step1Test extends OrdersReportContractTest {
    @Override
    protected OrdersReport newReport() {
        return new pl.training.workshop.m6.s09_composite.step1.OrdersXmlReport();
    }
}
