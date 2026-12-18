package pl.training.workshop.m6.s12_template_method;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s12 step2")
final class Step2Test extends SalesReportContractTest {
    @Override
    protected SalesReportRenderer newCsvReport() {
        return new pl.training.workshop.m6.s12_template_method.step2.CsvSalesReport();
    }

    @Override
    protected SalesReportRenderer newHtmlReport() {
        return new pl.training.workshop.m6.s12_template_method.step2.HtmlSalesReport();
    }
}
