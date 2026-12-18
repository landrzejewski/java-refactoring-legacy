package pl.training.workshop.m6.s12_template_method;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s12 step3")
final class Step3Test extends SalesReportContractTest {
    @Override
    protected SalesReportRenderer newCsvReport() {
        return new pl.training.workshop.m6.s12_template_method.step3.CsvSalesReport();
    }

    @Override
    protected SalesReportRenderer newHtmlReport() {
        return new pl.training.workshop.m6.s12_template_method.step3.HtmlSalesReport();
    }
}
