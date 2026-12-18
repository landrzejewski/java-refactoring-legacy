package pl.training.workshop.m7.s05_break_method;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s05 step2")
final class Step2Test extends SalesReportContractTest {
    @Override
    protected SalesReport report() {
        return new pl.training.workshop.m7.s05_break_method.step2.SalesSummaryReport();
    }
}
