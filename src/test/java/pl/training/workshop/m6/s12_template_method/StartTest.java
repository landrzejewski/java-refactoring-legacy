package pl.training.workshop.m6.s12_template_method;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s12 start")
final class StartTest extends SalesReportContractTest {
    @Override
    protected SalesReportRenderer newCsvReport() {
        return new pl.training.workshop.m6.s12_template_method.start.CsvSalesReport();
    }

    @Override
    protected SalesReportRenderer newHtmlReport() {
        return new pl.training.workshop.m6.s12_template_method.start.HtmlSalesReport();
    }
}
