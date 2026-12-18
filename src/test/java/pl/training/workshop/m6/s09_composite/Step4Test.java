package pl.training.workshop.m6.s09_composite;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s09 step4")
final class Step4Test extends OrdersReportContractTest {
    @Override
    protected OrdersReport newReport() {
        return new pl.training.workshop.m6.s09_composite.step4.OrdersXmlReport();
    }

    @Override
    protected Integer lineCount(List<Order> orders) {
        return new pl.training.workshop.m6.s09_composite.step4.OrdersXmlReport().lineCount(orders);
    }
}
