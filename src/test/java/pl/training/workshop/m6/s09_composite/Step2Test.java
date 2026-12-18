package pl.training.workshop.m6.s09_composite;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s09 step2")
final class Step2Test extends OrdersReportContractTest {
    @Override
    protected OrdersReport newReport() {
        return new pl.training.workshop.m6.s09_composite.step2.OrdersXmlReport();
    }
}
