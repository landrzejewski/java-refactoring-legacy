package pl.training.workshop.m6.s12_template_method;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s12 step1")
final class Step1Test extends SalesReportContractTest {
    @Override
    protected SalesReportRenderer newCsvReport() {
        return new pl.training.workshop.m6.s12_template_method.step1.CsvSalesReport();
    }

    @Override
    protected SalesReportRenderer newHtmlReport() {
        return new pl.training.workshop.m6.s12_template_method.step1.HtmlSalesReport();
    }
}
