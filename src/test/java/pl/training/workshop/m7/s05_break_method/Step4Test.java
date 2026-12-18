package pl.training.workshop.m7.s05_break_method;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s05 step4")
final class Step4Test extends SalesReportContractTest {
    @Override
    protected SalesReport report() {
        return new pl.training.workshop.m7.s05_break_method.step4.SalesSummaryReport();
    }
}
